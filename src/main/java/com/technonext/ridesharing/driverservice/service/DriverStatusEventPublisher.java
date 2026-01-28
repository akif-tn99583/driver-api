package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.model.dto.response.DriverAccountStatusResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Log4j2
public class DriverStatusEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.driver-status}")
    private String driverStatusTopic;

    @Async
    public void publish(String driverId, DriverAccountStatusResponse payload) {
        try {
            kafkaTemplate.send(driverStatusTopic, driverId, payload);
            log.info("Published DriverAccountStatusResponse for driverId={} to topic={}", driverId, driverStatusTopic);
        } catch (Exception e) {
            log.warn("Failed to publish DriverAccountStatusResponse for driverId={} to topic={}", driverId, driverStatusTopic, e);
        }
    }
}


