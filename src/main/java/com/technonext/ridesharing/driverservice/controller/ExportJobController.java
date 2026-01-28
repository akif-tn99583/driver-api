package com.technonext.ridesharing.driverservice.controller;

import com.technonext.ridesharing.driverservice.service.export.job.ExportJob;
import com.technonext.ridesharing.driverservice.service.export.job.ExportJobStateManager;
import com.technonext.ridesharing.driverservice.service.export.kafka.ExportJobMessage;
import com.technonext.ridesharing.driverservice.service.export.kafka.KafkaJobProducer;
import com.technonext.ridesharing.driverservice.service.export.query.model.FilterCriteria;
import com.technonext.ridesharing.driverservice.service.export.query.model.FilterOperator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST API for managing export jobs.
 * <p>
 * Endpoints:
 * - POST /api/export/driver - Create driver export job
 * - GET /api/export/job/{jobId} - Get job status
 */
@Slf4j
@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
public class ExportJobController {

    private final ExportJobStateManager jobStateManager;
    private final KafkaJobProducer kafkaJobProducer;

    /**
     * Create a new driver export job.
     * <p>
     * Example request:
     * POST /api/export/driver
     * {
     *   "userId": "user123",
     *   "columns": ["firstName", "lastName", "email", "phoneNumber", "city"],
     *   "filters": {
     *     "status": "ACTIVE",
     *     "cities": ["Dhaka", "Chittagong"]
     *   }
     * }
     */
    @PostMapping("/driver")
    public ResponseEntity<ExportJobResponse> createDriverExport(
            @RequestBody DriverExportRequest request) {

        log.info("Received driver export request: userId={}, columns={}, filters={}",
                request.getUserId(), request.getColumns(), request.getFilters());

        // Build filter criteria from request
        List<FilterCriteria> filters = buildFilterCriteria(request.getFilters());

        // Generate filename
        String fileName = generateFileName("drivers_export");

        // Create export job in Redis
        ExportJob job = jobStateManager.createJob(
                request.getUserId(),
                "com.technonext.ridesharing.driverservice.model.entity.Driver",
                filters,
                request.getColumns(),
                fileName
        );

        // Submit to Kafka for async processing
        ExportJobMessage message = ExportJobMessage.builder()
                .jobId(job.getJobId())
                .userId(job.getUserId())
                .entityClass(job.getEntityClass())
                .filterCriteria(job.getFilterCriteria())
                .selectedColumns(job.getSelectedColumns())
                .fileName(job.getFileName())
                .attemptNumber(1)
                .submittedAt(LocalDateTime.now())
                .build();

        kafkaJobProducer.submitJob(message);

        log.info("Export job created and submitted: jobId={}", job.getJobId());

        return ResponseEntity.ok(ExportJobResponse.builder()
                .jobId(job.getJobId())
                .status(job.getStatus().name())
                .message("Export job created successfully. Check status at /api/export/job/" + job.getJobId())
                .build());
    }

    /**
     * Get export job status.
     * <p>
     * Example: GET /api/export/job/550e8400-e29b-41d4-a716-446655440000
     */
    @GetMapping("/job/{jobId}")
    public ResponseEntity<ExportJobStatusResponse> getJobStatus(@PathVariable String jobId) {
        log.debug("Fetching job status: jobId={}", jobId);

        Optional<ExportJob> jobOpt = jobStateManager.getJob(jobId);

        if (jobOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ExportJob job = jobOpt.get();

        ExportJobStatusResponse response = ExportJobStatusResponse.builder()
                .jobId(job.getJobId())
                .status(job.getStatus().name())
                .progress(job.getProgress())
                .totalRows(job.getTotalRows())
                .processedRows(job.getProcessedRows())
                .fileUrl(job.getFileUrl())
                .fileUrlExpiresAt(job.getFileUrlExpiresAt())
                .fileSizeBytes(job.getFileSizeBytes())
                .errorMessage(job.getErrorMessage())
                .createdAt(job.getCreatedAt())
                .completedAt(job.getCompletedAt())
                .build();

        return ResponseEntity.ok(response);
    }

    // ==================== Helper Methods ====================

    /**
     * Build FilterCriteria list from request filters map.
     * Maps API field names to actual Driver entity field names.
     */
    private List<FilterCriteria> buildFilterCriteria(Map<String, Object> filters) {
        if (filters == null || filters.isEmpty()) {
            return List.of();
        }

        List<FilterCriteria> criteria = new ArrayList<>();

        // Handle "availabilityStatus" field (ONLINE, OFFLINE, BUSY)
        if (filters.containsKey("availabilityStatus")) {
            String status = filters.get("availabilityStatus").toString();
            criteria.add(FilterCriteria.equals("availabilityStatus", status));
        }

        // Handle "accountStatus" field (ACTIVE, INACTIVE, SUSPENDED, DELETED)
        if (filters.containsKey("accountStatus")) {
            String status = filters.get("accountStatus").toString();
            criteria.add(FilterCriteria.equals("accountStatus", status));
        }

        // Handle "registrationStatus" field
        if (filters.containsKey("registrationStatus")) {
            String status = filters.get("registrationStatus").toString();
            criteria.add(FilterCriteria.equals("registrationStatus", status));
        }

        // Handle "cityCode" field (single value)
        if (filters.containsKey("cityCode")) {
            String cityCode = filters.get("cityCode").toString();
            criteria.add(FilterCriteria.equals("cityCode", cityCode));
        }

        // Handle "cityCodes" field (IN operator - multiple cities)
        if (filters.containsKey("cityCodes")) {
            Object citiesObj = filters.get("cityCodes");
            if (citiesObj instanceof List) {
                List<?> cities = (List<?>) citiesObj;
                if (!cities.isEmpty()) {
                    criteria.add(FilterCriteria.builder()
                            .field("cityCode")
                            .operator(FilterOperator.IN)
                            .value(cities)
                            .build());
                }
            }
        }

        // Handle "serviceTypeCode" field
        if (filters.containsKey("serviceTypeCode")) {
            String serviceType = filters.get("serviceTypeCode").toString();
            criteria.add(FilterCriteria.equals("serviceTypeCode", serviceType));
        }

        // Handle "mobileVerified" flag (mobile_verified_at IS NOT NULL)
        if (filters.containsKey("mobileVerified")) {
            Boolean verified = (Boolean) filters.get("mobileVerified");
            if (verified != null) {
                if (verified) {
                    criteria.add(FilterCriteria.isNotNull("mobileVerifiedAt"));
                } else {
                    criteria.add(FilterCriteria.isNull("mobileVerifiedAt"));
                }
            }
        }

        // Handle "emailVerified" flag
        if (filters.containsKey("emailVerified")) {
            Boolean verified = (Boolean) filters.get("emailVerified");
            if (verified != null) {
                if (verified) {
                    criteria.add(FilterCriteria.isNotNull("emailVerifiedAt"));
                } else {
                    criteria.add(FilterCriteria.isNull("emailVerifiedAt"));
                }
            }
        }

        // Handle "deletionRequested" flag (drivers who requested deletion)
        if (filters.containsKey("deletionRequested")) {
            Boolean requested = (Boolean) filters.get("deletionRequested");
            if (requested != null) {
                if (requested) {
                    criteria.add(FilterCriteria.isNotNull("deletionRequestedAt"));
                } else {
                    criteria.add(FilterCriteria.isNull("deletionRequestedAt"));
                }
            }
        }

        return criteria;
    }

    /**
     * Generate timestamped filename
     */
    private String generateFileName(String prefix) {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return prefix + "_" + timestamp + ".csv";
    }

    // ==================== DTOs ====================

    /**
     * Request DTO for driver export
     */
    @lombok.Data
    public static class DriverExportRequest {
        private String userId;
        private List<String> columns;
        private Map<String, Object> filters;
    }

    /**
     * Response DTO for job creation
     */
    @lombok.Data
    @lombok.Builder
    public static class ExportJobResponse {
        private String jobId;
        private String status;
        private String message;
    }

    /**
     * Response DTO for job status
     */
    @lombok.Data
    @lombok.Builder
    public static class ExportJobStatusResponse {
        private String jobId;
        private String status;
        private Double progress;
        private Long totalRows;
        private Long processedRows;
        private String fileUrl;
        private LocalDateTime fileUrlExpiresAt;
        private Long fileSizeBytes;
        private String errorMessage;
        private LocalDateTime createdAt;
        private LocalDateTime completedAt;
    }
}