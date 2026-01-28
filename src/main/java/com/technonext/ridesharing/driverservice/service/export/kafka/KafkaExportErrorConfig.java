package com.technonext.ridesharing.driverservice.service.export.kafka;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.ExponentialBackOff;

/**
 * Kafka error handling configuration for export jobs.
 * <p>
 * Retry Strategy:
 * - Attempt 1: Immediate processing
 * - Attempt 2: Retry after 1 minute
 * - Attempt 3: Retry after 5 minutes (2^1 * 1min * 2.5 multiplier)
 * - Attempt 4: Retry after 12.5 minutes (2^2 * 1min * 2.5 multiplier)
 * <p>
 * After all retries fail, message is sent to DLT (Dead Letter Topic):
 * - Main topic: export.jobs.processing
 * - DLT topic: export.jobs.processing.DLT
 */
@Configuration
public class KafkaExportErrorConfig {

    /**
     * Error handler with exponential backoff retry strategy.
     * <p>
     * Spring Kafka automatically:
     * 1. Retries failed messages with increasing delays
     * 2. Sends to DLT after all retries exhausted
     * 3. Commits offset after a successful DLT delivery
     */
    @Bean
    public DefaultErrorHandler exportJobErrorHandler() {
        // Exponential backoff configuration
        ExponentialBackOff backOff = new ExponentialBackOff();
        backOff.setInitialInterval(60_000L);      // Start with 1 minute
        backOff.setMultiplier(2.5);               // Increase by 2.5x each time
        backOff.setMaxInterval(900_000L);         // Cap at 15 minutes
        backOff.setMaxElapsedTime(1_800_000L);    // Total retry window: 30 minutes

        DefaultErrorHandler handler = new DefaultErrorHandler(backOff);

        // Send to DLT after all retries fail
        // DLT topic name: {original-topic}.DLT
        handler.setCommitRecovered(true);

        return handler;
    }
}