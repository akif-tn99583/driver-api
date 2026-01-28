package com.technonext.ridesharing.driverservice.service.export.worker;

import com.technonext.ridesharing.driverservice.service.export.kafka.ExportJobMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Kafka consumer for export job processing.
 * <p>
 * Listens to 'export.jobs.processing' topic and processes jobs asynchronously
 * using CompletableFuture to avoid blocking Kafka consumer threads.
 * <p>
 * Flow:
 * 1. Receive message from Kafka
 * 2. Hand off to CompletableFuture with dedicated thread pool
 * 3. Return immediately (Kafka thread freed)
 * 4. Worker thread processes job in background
 * 5. On failure: Kafka retries with exponential backoff
 * 6. After all retries: Message sent to DLT
 */
@Slf4j
@Service
public class ExportJobConsumer {

    private final ExportJobExecutor executor;
    private final Executor threadPool;

    // Manual constructor to use @Qualifier
    public ExportJobConsumer(
            ExportJobExecutor executor,
            @Qualifier("exportWorkerThreadPool") Executor threadPool) {
        this.executor = executor;
        this.threadPool = threadPool;
    }

    /**
     * Consume export job messages from Kafka.
     * <p>
     * Processing happens asynchronously via CompletableFuture.
     * This method returns immediately, freeing Kafka consumer thread.
     *
     * @param message Export job message
     */
    @KafkaListener(
            topics = "${kafka.topics.export-jobs}",
            groupId = "export-job-workers",
            containerFactory = "exportJobKafkaListenerContainerFactory"
    )
    public void consumeExportJob(ExportJobMessage message) {
        log.info("Received export job from Kafka: jobId={}, userId={}, entityClass={}, attempt={}",
                message.getJobId(),
                message.getUserId(),
                message.getEntityClass(),
                message.getAttemptNumber());

        // Execute asynchronously using CompletableFuture
        CompletableFuture
                .runAsync(() -> {
                    // This runs in dedicated worker thread pool
                    executor.execute(message);
                }, threadPool)  // ← Uses our custom thread pool!
                .exceptionally(ex -> {
                    // Exception handler - logs error and re-throws
                    log.error("Export job processing failed in worker thread: jobId={}, error={}",
                            message.getJobId(), ex.getMessage());

                    // Re-throw to trigger Kafka retry mechanism
                    if (ex instanceof RuntimeException) {
                        throw (RuntimeException) ex;
                    } else {
                        throw new RuntimeException("Export job failed", ex);
                    }
                });

        // Method returns immediately - Kafka consumer thread is freed! ✅
        log.debug("Export job handed off to worker thread: jobId={}", message.getJobId());
    }
}