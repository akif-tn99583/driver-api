package com.technonext.ridesharing.driverservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {

    @Value("${kafka.topics.incoming}")
    String incoming;

    @Bean
    public NewTopic topicIncoming() {
        return new NewTopic(incoming, 3, (short) 1);
    }

    @Value("${kafka.topics.export-jobs:export.jobs.processing}")
    String exportJobs;

    @Bean
    public NewTopic topicExportJobs() {
        return new NewTopic(exportJobs, 3, (short) 1);
    }
}


