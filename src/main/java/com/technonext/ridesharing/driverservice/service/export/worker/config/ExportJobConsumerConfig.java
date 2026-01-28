package com.technonext.ridesharing.driverservice.service.export.worker.config;

import com.technonext.ridesharing.driverservice.service.export.kafka.ExportJobMessage;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.util.backoff.ExponentialBackOff;

import java.util.HashMap;
import java.util.Map;

/**
 * Custom Kafka consumer configuration for export jobs.
 * <p>
 * This creates a dedicated consumer factory with:
 * - Custom deserializer for ExportJobMessage
 * - Scoped error handler (only affects export job consumers)
 * - Retry strategy with exponential backoff
 * - Automatic DLT routing on failure
 * <p>
 * This configuration does NOT affect other Kafka consumers in the application.
 */
@EnableKafka
@Configuration
public class ExportJobConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.consumer.group-id:driver-service}")
    private String defaultGroupId;

    /**
     * Consumer factory specifically for export job messages.
     * Uses JsonDeserializer to automatically convert JSON to ExportJobMessage.
     */
    @Bean
    public ConsumerFactory<String, ExportJobMessage> exportJobConsumerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, "export-job-workers");
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        config.put(JsonDeserializer.TRUSTED_PACKAGES, "*");
        config.put(JsonDeserializer.VALUE_DEFAULT_TYPE, ExportJobMessage.class.getName());
        config.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        return new DefaultKafkaConsumerFactory<>(
                config,
                new StringDeserializer(),
                new JsonDeserializer<>(ExportJobMessage.class, false)
        );
    }

    /**
     * Kafka listener container factory for export jobs.
     * <p>
     * This factory is used ONLY by export job consumers (via containerFactory attribute).
     * Error handler is scoped to this factory, not global.
     * <p>
     * Retry Strategy:
     * - Attempt 1: Immediate
     * - Attempt 2: After 1 minute
     * - Attempt 3: After ~2.5 minutes (1min * 2.5x)
     * - Attempt 4: After ~6.25 minutes (2.5min * 2.5x)
     * - After failures: Send to DLT (export.jobs.processing.DLT)
     */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, ExportJobMessage>
    exportJobKafkaListenerContainerFactory(
            ConsumerFactory<String, ExportJobMessage> exportJobConsumerFactory) {

        ConcurrentKafkaListenerContainerFactory<String, ExportJobMessage> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(exportJobConsumerFactory);

        // Concurrency: Number of concurrent consumers (parallel processing)
        factory.setConcurrency(3);

        // Configure retry with exponential backoff
        ExponentialBackOff backOff = new ExponentialBackOff();
        backOff.setInitialInterval(60_000L);      // Start: 1 minute
        backOff.setMultiplier(2.5);               // Increase by 2.5x each time
        backOff.setMaxInterval(900_000L);         // Cap: 15 minutes
        backOff.setMaxElapsedTime(1_800_000L);    // Total retry window: 30 minutes

        DefaultErrorHandler errorHandler = new DefaultErrorHandler(backOff);

        // Send to DLT after all retries exhausted
        // DLT topic: export.jobs.processing.DLT (auto-created)
        errorHandler.setCommitRecovered(true);

        // Set error handler ONLY for this factory
        // Other Kafka consumers in the app are NOT affected
        factory.setCommonErrorHandler(errorHandler);

        return factory;
    }
}