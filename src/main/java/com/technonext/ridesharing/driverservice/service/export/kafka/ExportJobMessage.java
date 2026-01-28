package com.technonext.ridesharing.driverservice.service.export.kafka;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.technonext.ridesharing.driverservice.service.export.query.model.FilterCriteria;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Message sent through Kafka for async export job processing.
 * <p>
 * Contains minimal job specification needed for worker to process.
 * Full job details are stored in Redis (referenced by jobId).
 * <p>
 * Kafka Topics:
 * - Main: export.jobs.processing
 * - DLT: export.jobs.processing.DLT (auto-created on retry failure)
 * <p>
 * MODIFIED: Now uses List<FilterCriteria> instead of Object for type-safe filtering
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExportJobMessage {

    /**
     * Job identifier (matches Redis key)
     */
    private String jobId;

    /**
     * User who requested the export
     */
    private String userId;

    /**
     * Entity class to export (fully qualified name)
     * Example: "com.technonext.ridesharing.driverservice.model.entity.Driver"
     */
    private String entityClass;

    /**
     * MODIFIED: Filter criteria for querying data.
     * Now uses type-safe FilterCriteria instead of Object.
     * Serialized as JSON in Kafka.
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
     * List of field names to include in CSV
     * Example: ["firstName", "email", "mobileNumber"]
     */
    private List<String> selectedColumns;

    /**
     * Desired filename for the export
     * Example: "drivers_export_20241217.csv"
     */
    private String fileName;

    /**
     * Attempt number for retry tracking
     * 1 = first attempt, 2 = first retry, 3 = second retry
     */
    @Builder.Default
    private Integer attemptNumber = 1;

    /**
     * When this job was submitted to Kafka
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime submittedAt;
}