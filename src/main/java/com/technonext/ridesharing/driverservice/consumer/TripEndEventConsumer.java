package com.technonext.ridesharing.driverservice.consumer;

import com.technonext.ridesharing.driverservice.model.dto.event.TripEndEvent;
import com.technonext.ridesharing.driverservice.service.DriverService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@Log4j2
@RequiredArgsConstructor
public class TripEndEventConsumer {

    private final DriverService driverService;

    @KafkaListener(
            topics = "#{kafkaProperties.topics.tripEndEvent}",
            containerFactory = "tripEndEventListenerFactory"
    )
    public void consumeTripEndEvent(@Payload TripEndEvent event) {
        long startTime = System.currentTimeMillis();

        try {
            log.info("✅ Received TripEndEvent: tripId={}, driverId={}, status={}",
                    event.getTripId(), event.getPairedDriverId(), event.getStatus());

            // Increment driver's total trips completed
            log.info("Incrementing total trips completed for driverId={}", event.getPairedDriverId());
            driverService.incrementTripsCompleted(event.getPairedDriverId());

            logProcessingTime(startTime, "SUCCESS");
        } catch (Exception e) {
            log.warn("Failed to process TripEndEvent", e);
            logProcessingTime(startTime, "FAILED");
        }
    }

    private void logProcessingTime(long startTime, String status) {
        long duration = System.currentTimeMillis() - startTime;
        log.debug("Processing time for TripEndEvent: {} ms (Status: {})", duration, status);
    }
}
