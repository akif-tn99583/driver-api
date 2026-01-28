package com.technonext.ridesharing.driverservice.service.export.job;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.technonext.ridesharing.driverservice.service.export.query.model.FilterCriteria;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Export job entity stored in Redis.
 * Contains all information needed to track and retry an export job.
 * <p>
 * Redis storage:
 * - Key: "export:job:{jobId}"
 * - Value: JSON serialized ExportJob
 * - TTL: 24 hours
 * <p>
 * MODIFIED: Now uses List<FilterCriteria> instead of Object for type-safe filtering
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExportJob {

    // ==================== Identity ====================

    /**
     * Unique job identifier (UUID v4)
     */
    private String jobId;

    /**
     * User ID who requested this export
     */
    private String userId;

    // ==================== Job Specification ====================

    /**
     * Fully qualified class name of entity to export
     * Example: "com.technonext.ridesharing.driverservice.model.entity.Driver"
     */
    private String entityClass;

    /**
     * MODIFIED: Filter criteria for querying data.
     * Now uses type-safe FilterCriteria instead of Object.
     * <p>
     * Example:
     * [
     *   {field: "status", operator: "EQUALS", value: "ACTIVE"},
     *   {field: "city", operator: "IN", value: ["Dhaka", "Chittagong"]}
     * ]
     */
    @Builder.Default
    private List<FilterCriteria> filterCriteria = List.of();

    /**
     * List of field names to include in CSV export.
     * Example: ["firstName", "email", "mobileNumber"]
     */
    private List<String> selectedColumns;

    /**
     * Desired filename for the export.
     * Example: "drivers_export_20241216_103045.csv"
     */
    private String fileName;

    // ==================== Status & Progress ====================

    /**
     * Current job status
     */
    private ExportJobStatus status;

    /**
     * Progress percentage (0.0 to 100.0)
     * Updated by worker for long-running jobs
     */
    private Double progress;

    /**
     * Total number of rows to be exported
     * Set when worker starts processing
     */
    private Long totalRows;

    /**
     * Number of rows processed so far
     * Updated periodically by worker
     */
    private Long processedRows;

    // ==================== Result ====================

    /**
     * MinIO pre-signed URL to download the exported CSV file.
     * Only populated when status = COMPLETED
     */
    private String fileUrl;

    /**
     * When the pre-signed fileUrl expires (ISO datetime string)
     * Example: "2024-12-16T15:00:00Z"
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    private LocalDateTime fileUrlExpiresAt;

    /**
     * Size of the generated CSV file in bytes
     * Useful for showing "Download 2.5 MB" to user
     */
    private Long fileSizeBytes;

    // ==================== Error Handling ====================

    /**
     * Error message if job failed.
     * Contains exception message or failure reason.
     */
    private String errorMessage;

    /**
     * Number of times this job has been retried.
     * Kafka DLQ will increment this on each retry.
     */
    @Builder.Default
    private Integer retryCount = 0;

    // ==================== Timestamps ====================

    /**
     * When this job was created
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    /**
     * Last time this job was updated
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;

    /**
     * When this job completed (success or failure)
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime completedAt;
}