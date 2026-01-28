package com.technonext.ridesharing.driverservice.service.export.worker;

import com.technonext.ridesharing.driverservice.service.export.job.ExportJobStateManager;
import com.technonext.ridesharing.driverservice.service.export.kafka.ExportJobMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Consumer for Dead Letter Topic (DLT) handling permanently failed export jobs.
 * <p>
 * Messages arrive here after all retry attempts have been exhausted.
 * This is the final stop for failed jobs.
 * <p>
 * Responsibilities:
 * 1. Log permanent failure
 * 2. Update Redis job status to FAILED
 * 3. (Future) Notify user via email/notification
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExportJobDltConsumer {

    private final ExportJobStateManager jobStateManager;

    /**
     * Handle permanently failed export jobs from DLT.
     * <p>
     * This consumer processes messages from the Dead Letter Topic
     * that have failed all retry attempts.
     *
     * @param message Failed export job message
     */
    @KafkaListener(
            topics = "export.jobs.processing.DLT",
            groupId = "export-job-dlt-handler"
    )
    public void handleFailedJob(ExportJobMessage message) {
        String jobId = message.getJobId();

        log.error("Export job permanently failed after all retries: " +
                        "jobId={}, userId={}, entityClass={}, attemptNumber={}",
                jobId,
                message.getUserId(),
                message.getEntityClass(),
                message.getAttemptNumber());

        try {
            // Update Redis job status to FAILED
            String errorMessage = String.format(
                    "Export job failed after %d retry attempts. " +
                            "Please contact support or try again later.",
                    message.getAttemptNumber()
            );

            jobStateManager.markFailed(jobId, errorMessage);

            log.info("Job marked as FAILED in Redis: jobId={}", jobId);

            // TODO Phase 6: Send notification to user
            // notificationService.notifyJobFailed(message.getUserId(), jobId, errorMessage);

        } catch (Exception e) {
            log.error("Failed to update DLT job status in Redis: jobId={}", jobId, e);
            // Don't re-throw - we don't want DLT messages to retry infinitely
        }
    }
}