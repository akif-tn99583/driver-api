package com.technonext.ridesharing.driverservice.service.export.job;

/**
 * Status lifecycle for export jobs.
 * <p>
 * Flow:
 * PENDING → PROCESSING → COMPLETED (success path)
 *                      → FAILED (after all retries are exhausted)
 */
public enum ExportJobStatus {

    /**
     * Job created and submitted to Kafka queue.
     * Waiting for worker to pick it up.
     */
    PENDING,

    /**
     * Worker has picked up the job and is generating CSV.
     * Progress updates may be available.
     */
    PROCESSING,

    /**
     * CSV generation completed successfully.
     * File uploaded to MinIO and URL is available.
     */
    COMPLETED,

    /**
     * Job failed after all retry attempts exhausted.
     * Error message contains failure details.
     */
    FAILED
}