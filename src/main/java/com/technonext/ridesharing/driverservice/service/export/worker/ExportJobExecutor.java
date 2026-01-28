package com.technonext.ridesharing.driverservice.service.export.worker;

import com.technonext.ridesharing.driverservice.service.export.job.ExportJobStateManager;
import com.technonext.ridesharing.driverservice.service.export.job.ExportJobStatus;
import com.technonext.ridesharing.driverservice.service.export.kafka.ExportJobMessage;
import com.technonext.ridesharing.driverservice.service.export.query.model.DynamicQueryRequest;
import com.technonext.ridesharing.driverservice.service.export.query.DynamicQueryService;
import com.technonext.ridesharing.driverservice.service.export.storage.MinioExportStorage;
import com.technonext.ridesharing.driverservice.util.csv.CsvColumnConfig;
import com.technonext.ridesharing.driverservice.util.csv.GenericCsvGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Executor service that performs the actual export job processing.
 * <p>
 * Processing steps:
 * 1. Update job status to PROCESSING in Redis
 * 2. Query database for data using DynamicQueryService (MODIFIED)
 * 3. Generate CSV using GenericCsvGenerator
 * 4. Upload CSV to MinIO
 * 5. Update job status to COMPLETED in Redis
 * <p>
 * MODIFIED: Now uses DynamicQueryService for flexible querying
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExportJobExecutor {

    private final ExportJobStateManager jobStateManager;
    private final GenericCsvGenerator csvGenerator;
    private final MinioExportStorage minioStorage;
    private final DynamicQueryService dynamicQueryService; // NEW: Dynamic query service

    /**
     * Execute export job processing.
     * This method is called asynchronously via CompletableFuture.
     *
     * @param message Export job message from Kafka
     * @throws RuntimeException if processing fails (triggers Kafka retry)
     */
    public void execute(ExportJobMessage message) {
        String jobId = message.getJobId();

        log.info("Starting export job execution: jobId={}, entityClass={}, userId={}",
                jobId, message.getEntityClass(), message.getUserId());

        try {
            // Step 1: Update status to PROCESSING
            jobStateManager.updateStatus(jobId, ExportJobStatus.PROCESSING);
            log.info("Job status updated to PROCESSING: jobId={}", jobId);

            // Step 2: Query database for data using DynamicQueryService
            List<?> data = queryData(message);
            log.info("Data queried successfully: jobId={}, rowCount={}", jobId, data.size());

            // Step 3: Generate CSV
            byte[] csvBytes = generateCsv(data, message.getSelectedColumns());
            log.info("CSV generated: jobId={}, size={} bytes", jobId, csvBytes.length);

            // Step 4: Upload to MinIO
            String fileUrl = minioStorage.uploadCsvAndGetUrl(
                    jobId,
                    message.getFileName(),
                    csvBytes
            );
            LocalDateTime urlExpiresAt = minioStorage.getUrlExpiryTime();
            log.info("CSV uploaded to MinIO: jobId={}, fileUrl={}", jobId, fileUrl);

            // Step 5: Update status to COMPLETED
            jobStateManager.markCompleted(
                    jobId,
                    fileUrl,
                    urlExpiresAt,
                    (long) csvBytes.length
            );

            log.info("Export job completed successfully: jobId={}, rows={}, fileSize={} bytes",
                    jobId, data.size(), csvBytes.length);

        } catch (Exception e) {
            log.error("Export job execution failed: jobId={}, error={}",
                    jobId, e.getMessage(), e);

            // Re-throw to trigger Kafka retry mechanism
            throw new RuntimeException("Export job failed: " + e.getMessage(), e);
        }
    }

    /**
     * MODIFIED: Query database using DynamicQueryService.
     * <p>
     * Builds a DynamicQueryRequest from the message and executes it.
     * Supports filtering with type-safe FilterCriteria.
     *
     * @param message Export job message
     * @return List of entities to export
     */
    private List<?> queryData(ExportJobMessage message) {
        log.debug("Querying data: entityClass={}, filters={}",
                message.getEntityClass(),
                message.getFilterCriteria() != null ? message.getFilterCriteria().size() : 0);

        // Build dynamic query request
        DynamicQueryRequest queryRequest = DynamicQueryRequest.builder()
                .entityClassName(message.getEntityClass())
                .filters(message.getFilterCriteria())
                .columnsToValidate(message.getSelectedColumns())
                .build();

        // Execute query using DynamicQueryService
        List<?> data = dynamicQueryService.executeQuery(queryRequest);

        log.debug("Query completed: rowCount={}", data.size());
        return data;
    }

    /**
     * Generate CSV from data using Phase 1 CSV generator.
     *
     * @param data List of entities
     * @param selectedColumns Field names to include
     * @return CSV file as byte array
     */
    private byte[] generateCsv(List<?> data, List<String> selectedColumns) {
        // Build column configurations
        List<CsvColumnConfig<Object>> columns = selectedColumns.stream()
                .map(fieldName -> CsvColumnConfig.<Object>of(fieldName, formatHeaderName(fieldName)))
                .collect(Collectors.toList());

        // Generate CSV to ByteArrayOutputStream
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        csvGenerator.generateCsv((List<Object>) data, columns, outputStream, true);

        return outputStream.toByteArray();
    }

    /**
     * Format field name to human-readable header.
     * Example: "firstName" -> "First Name"
     */
    private String formatHeaderName(String fieldName) {
        // Simple formatter: capitalize first letter and add spaces before capitals
        return fieldName.substring(0, 1).toUpperCase() +
                fieldName.substring(1).replaceAll("([A-Z])", " $1");
    }
}