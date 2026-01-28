package com.technonext.ridesharing.driverservice.aspect;

import com.technonext.ridesharing.driverservice.model.dto.response.DriverAccountStatusResponse;
import com.technonext.ridesharing.driverservice.model.entity.Driver;
import com.technonext.ridesharing.driverservice.service.DriverService;
import com.technonext.ridesharing.driverservice.service.DriverStatusEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
@Log4j2
public class DriverSaveUpdateEventAspect {

    private final DriverService driverService;
    private final DriverStatusEventPublisher publisher;

    @AfterReturning(pointcut = "execution(* com.technonext.ridesharing.driverservice.repository.DriverRepository.save*(..))",
            returning = "result")
    public void afterDriverSaved(JoinPoint jp, Object result) {
        log.debug("AOP aspect triggered for method: {}", jp.getSignature().getName());

        if (result instanceof Driver saved) {
            String driverId = saved.getPid();
            if (driverId == null) {
                log.debug("Driver ID is null, skipping Kafka event publishing");
                return;
            }
            try {
                log.info("Publishing Kafka event for driver ID: {}", driverId);
                DriverAccountStatusResponse status = driverService.getDriverStatusById(driverId);
                publisher.publish(driverId, status);
                log.info("Successfully published Kafka event for driver ID: {}", driverId);
            } catch (Exception e) {
                log.error("Failed to publish Kafka event for driver ID: {}", driverId, e);
            }
        } else {
            log.debug("Result is not a Driver instance: {}", result != null ? result.getClass().getSimpleName() : "null");
        }
    }
}


