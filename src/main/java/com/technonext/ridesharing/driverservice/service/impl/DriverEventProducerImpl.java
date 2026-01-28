package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.config.properties.KafkaProperties;
import com.technonext.ridesharing.driverservice.model.dto.event.DriverCreatedEvent;
import com.technonext.ridesharing.driverservice.service.DriverEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;


@Log4j2
@Service
@RequiredArgsConstructor
public class DriverEventProducerImpl implements DriverEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaProperties kafkaProperties;

    @Override
    @Async
    public void publishDriver(String driverId, String mobileNumber, String fullName) {
        try {
            DriverCreatedEvent event = new DriverCreatedEvent(driverId, mobileNumber, fullName);

            String topic = kafkaProperties.getTopics().getDriverCreated();
            log.info("Publishing DriverCreationEvent to topic: {}", topic);

            kafkaTemplate.send(topic, driverId, event);
            log.info("Successfully published DriverCreationEvent for driverId: {}", driverId);
        } catch (Exception e) {
            log.warn("Failed to publish DriverCreationEvent for driverId: {}", driverId, e);
        }
    }
}
