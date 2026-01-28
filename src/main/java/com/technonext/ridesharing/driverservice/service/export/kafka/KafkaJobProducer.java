package com.technonext.ridesharing.driverservice.service.export.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * Service for submitting export jobs to Kafka queue.
 * <p>
 * Jobs are sent to the 'export.jobs.processing' topic for async processing.
 * Worker consumers will pick up jobs and generate CSV exports.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaJobProducer {

    private final KafkaTemplate<String, ExportJobMessage> kafkaTemplate;

    @Value("${kafka.topics.export-jobs:export.jobs.processing}")
    private String exportJobsTopic;

    /**
     * Submit export job to Kafka queue for async processing.
     *
     * @param message Export job message
     * @return CompletableFuture with send result
     */
    public CompletableFuture<SendResult<String, ExportJobMessage>> submitJob(ExportJobMessage message) {
        log.info("Submitting export job to Kafka: jobId={}, userId={}, entityClass={}",
                message.getJobId(), message.getUserId(), message.getEntityClass());

        // Use jobId as message key for:
        // 1. Partitioning: Same jobId always goes to same partition
        // 2. Ordering: Retries for same job are ordered
        // 3. Debugging: Easy to track in Kafka logs
        CompletableFuture<SendResult<String, ExportJobMessage>> future =
                kafkaTemplate.send(exportJobsTopic, message.getJobId(), message);

        // Add callback for success/failure logging
        future.whenComplete((result, exception) -> {
            if (exception != null) {
                log.error("Failed to send export job to Kafka: jobId={}, error={}",
                        message.getJobId(), exception.getMessage(), exception);
            } else {
                log.info("Export job sent to Kafka successfully: jobId={}, partition={}, offset={}",
                        message.getJobId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });

        return future;
    }

    /**
     * Submit job synchronously (blocks until sent).
     * Use this when you need to ensure job is queued before returning.
     *
     * @param message Export job message
     * @throws RuntimeException if send fails
     */
    public void submitJobSync(ExportJobMessage message) {
        try {
            SendResult<String, ExportJobMessage> result = submitJob(message).get();
            log.info("Export job sent synchronously: jobId={}, offset={}",
                    message.getJobId(), result.getRecordMetadata().offset());
        } catch (Exception e) {
            log.error("Synchronous send failed: jobId={}", message.getJobId(), e);
            throw new RuntimeException("Failed to submit job to Kafka: " + e.getMessage(), e);
        }
    }
}