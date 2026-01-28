package com.technonext.ridesharing.driverservice.service.export.job;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Service for managing export job state in Redis.
 * <p>
 * Responsibilities:
 * - Create new export jobs
 * - Retrieve job status
 * - Update job progress
 * - Mark jobs as completed/failed
 * - Handle TTL (24 hours)
 * <p>
 * Redis Schema:
 * - Key: "export:job:{jobId}"
 * - Value: JSON serialized ExportJob
 * - TTL: 24 hours
 * <p>
 * Uses Spring Boot's auto-configured StringRedisTemplate.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExportJobStateManager {

    private static final String REDIS_KEY_PREFIX = "export:job:";
    private static final long TTL_HOURS = 24;

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

//    public ExportJobStateManager(
//            StringRedisTemplate redisTemplate,  // Spring Boot's default
//            @Qualifier("exportJobObjectMapper") ObjectMapper objectMapper) {
//        this.redisTemplate = redisTemplate;
//        this.objectMapper = objectMapper;
//    }

    /**
     * Create a new export job and store in Redis.
     *
     * @param userId User requesting the export
     * @param entityClass Fully qualified entity class name
     * @param filterCriteria Filter object (will be serialized to JSON)
     * @param selectedColumns List of field names to export
     * @param fileName Desired filename
     * @return Created job with generated jobId
     */
    public ExportJob createJob(String userId,
                               String entityClass,
                               Object filterCriteria,
                               List<String> selectedColumns,
                               String fileName) {

        String jobId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();

        ExportJob job = ExportJob.builder()
                .jobId(jobId)
                .userId(userId)
                .entityClass(entityClass)
                .filterCriteria(filterCriteria)
                .selectedColumns(selectedColumns)
                .fileName(fileName)
                .status(ExportJobStatus.PENDING)
                .progress(0.0)
                .retryCount(0)
                .createdAt(now)
                .updatedAt(now)
                .build();

        saveJob(job);

        log.info("Created export job: jobId={}, userId={}, entityClass={}, status={}",
                jobId, userId, entityClass, ExportJobStatus.PENDING);

        return job;
    }

    /**
     * Retrieve a job by ID.
     *
     * @param jobId Job identifier
     * @return Optional containing the job if found
     */
    public Optional<ExportJob> getJob(String jobId) {
        String key = buildKey(jobId);
        String json = redisTemplate.opsForValue().get(key);

        if (json == null) {
            log.debug("Job not found in Redis: jobId={}", jobId);
            return Optional.empty();
        }

        try {
            ExportJob job = objectMapper.readValue(json, ExportJob.class);
            return Optional.of(job);
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize job from Redis: jobId={}", jobId, e);
            return Optional.empty();
        }
    }

    /**
     * Update job status.
     *
     * @param jobId Job identifier
     * @param status New status
     * @return true if update succeeded, false if job not found
     */
    public boolean updateStatus(String jobId, ExportJobStatus status) {
        return updateJob(jobId, job -> {
            job.setStatus(status);
            job.setUpdatedAt(LocalDateTime.now());

            // Set completedAt when job reaches terminal state
            if (status == ExportJobStatus.COMPLETED || status == ExportJobStatus.FAILED) {
                job.setCompletedAt(LocalDateTime.now());
            }

            log.info("Updated job status: jobId={}, status={}", jobId, status);
        });
    }

    /**
     * Update job progress (for long-running exports).
     *
     * @param jobId Job identifier
     * @param progress Progress percentage (0-100)
     * @param processedRows Number of rows processed
     * @param totalRows Total rows to process
     * @return true if update succeeded
     */
    public boolean updateProgress(String jobId,
                                  double progress,
                                  long processedRows,
                                  long totalRows) {
        return updateJob(jobId, job -> {
            job.setProgress(progress);
            job.setProcessedRows(processedRows);
            job.setTotalRows(totalRows);
            job.setUpdatedAt(LocalDateTime.now());

            log.debug("Updated job progress: jobId={}, progress={}%, processed={}/{}",
                    jobId, String.format("%.1f", progress), processedRows, totalRows);
        });
    }

    /**
     * Mark job as completed with file URL.
     *
     * @param jobId Job identifier
     * @param fileUrl MinIO pre-signed URL
     * @param fileUrlExpiresAt When the URL expires
     * @param fileSizeBytes Size of the file in bytes
     * @return true if update succeeded
     */
    public boolean markCompleted(String jobId,
                                 String fileUrl,
                                 LocalDateTime fileUrlExpiresAt,
                                 Long fileSizeBytes) {
        return updateJob(jobId, job -> {
            job.setStatus(ExportJobStatus.COMPLETED);
            job.setProgress(100.0);
            job.setFileUrl(fileUrl);
            job.setFileUrlExpiresAt(fileUrlExpiresAt);
            job.setFileSizeBytes(fileSizeBytes);
            job.setUpdatedAt(LocalDateTime.now());
            job.setCompletedAt(LocalDateTime.now());

            log.info("Marked job as completed: jobId={}, fileUrl={}, fileSize={} bytes",
                    jobId, fileUrl, fileSizeBytes);
        });
    }

    /**
     * Mark job as failed with error message.
     *
     * @param jobId Job identifier
     * @param errorMessage Error description
     * @return true if update succeeded
     */
    public boolean markFailed(String jobId, String errorMessage) {
        return updateJob(jobId, job -> {
            job.setStatus(ExportJobStatus.FAILED);
            job.setErrorMessage(errorMessage);
            job.setUpdatedAt(LocalDateTime.now());
            job.setCompletedAt(LocalDateTime.now());

            log.error("Marked job as failed: jobId={}, error={}", jobId, errorMessage);
        });
    }

    /**
     * Increment retry count for failed job.
     * Used by Kafka DLQ handler.
     *
     * @param jobId Job identifier
     * @return true if update succeeded
     */
    public boolean incrementRetryCount(String jobId) {
        return updateJob(jobId, job -> {
            int newRetryCount = job.getRetryCount() + 1;
            job.setRetryCount(newRetryCount);
            job.setUpdatedAt(LocalDateTime.now());

            log.info("Incremented retry count: jobId={}, retryCount={}", jobId, newRetryCount);
        });
    }

    /**
     * Check if a job exists in Redis.
     *
     * @param jobId Job identifier
     * @return true if job exists
     */
    public boolean jobExists(String jobId) {
        String key = buildKey(jobId);
        Boolean exists = redisTemplate.hasKey(key);
        return exists != null && exists;
    }

    /**
     * Delete a job from Redis (manual cleanup).
     *
     * @param jobId Job identifier
     * @return true if job was deleted
     */
    public boolean deleteJob(String jobId) {
        String key = buildKey(jobId);
        Boolean deleted = redisTemplate.delete(key);

        if (deleted != null && deleted) {
            log.info("Deleted job from Redis: jobId={}", jobId);
            return true;
        }

        log.warn("Failed to delete job (may not exist): jobId={}", jobId);
        return false;
    }

    // ==================== Private Helper Methods ====================

    /**
     * Save job to Redis with TTL.
     */
    private void saveJob(ExportJob job) {
        String key = buildKey(job.getJobId());

        try {
            String json = objectMapper.writeValueAsString(job);
            redisTemplate.opsForValue().set(key, json, TTL_HOURS, TimeUnit.HOURS);

            log.debug("Saved job to Redis: key={}, ttl={}h", key, TTL_HOURS);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize job to JSON: jobId={}", job.getJobId(), e);
            throw new RuntimeException("Failed to save job to Redis", e);
        }
    }

    /**
     * Update an existing job using a mutation function.
     *
     * @param jobId Job identifier
     * @param mutation Function to modify the job
     * @return true if update succeeded, false if job not found
     */
    private boolean updateJob(String jobId, JobMutator mutation) {
        Optional<ExportJob> optionalJob = getJob(jobId);

        if (optionalJob.isEmpty()) {
            log.warn("Cannot update job - not found in Redis: jobId={}", jobId);
            return false;
        }

        ExportJob job = optionalJob.get();
        mutation.mutate(job);
        saveJob(job);

        return true;
    }

    /**
     * Build Redis key from job ID.
     */
    private String buildKey(String jobId) {
        return REDIS_KEY_PREFIX + jobId;
    }

    /**
     * Functional interface for job mutations.
     */
    @FunctionalInterface
    private interface JobMutator {
        void mutate(ExportJob job);
    }
}