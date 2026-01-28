package com.technonext.ridesharing.driverservice.config;


import com.technonext.ridesharing.driverservice.config.properties.KafkaProperties;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@RequiredArgsConstructor
public class KafkaTopicConfig {
    private final KafkaProperties kafkaProperties;

    @Bean
    public NewTopic driverCreatedTopic() {
        return TopicBuilder.name(kafkaProperties.getTopics().getDriverCreated())
                .partitions(5)
                .replicas(1)
                .build();
    }
}
