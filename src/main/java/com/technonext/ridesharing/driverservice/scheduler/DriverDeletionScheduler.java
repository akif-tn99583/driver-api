package com.technonext.ridesharing.driverservice.scheduler;

import com.technonext.ridesharing.driverservice.model.entity.Driver;
import com.technonext.ridesharing.driverservice.repository.DriverRepository;
import com.technonext.ridesharing.driverservice.service.DriverService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/**
 * Scheduled job to permanently delete driver accounts after grace period expires.
 * Note: Distributed locking temporarily removed - will be re-added when needed.
 */
@Component
@RequiredArgsConstructor
@Log4j2
public class DriverDeletionScheduler {

    private final DriverRepository driverRepository;
    private final DriverService driverService;

    @Value("${driver.deletion.grace-period-days:30}")
    private int deletionGracePeriodDays;

    @Scheduled(cron = "0 */10 * * * ?") // Every 10 minutes
    public void permanentlyDeleteDrivers() {
        log.info("Starting scheduled job to permanently delete drivers after grace period");
        runDeletionJob();
    }

    /**
     * Executes the actual deletion logic.
     * Any exception thrown here will be logged by Spring's scheduler infrastructure,
     * while the outer method guarantees proper lock release.
     */
    private void runDeletionJob() {
        // Calculate the cutoff date: current time minus grace period
        Instant cutoffDate = Instant.now().minusSeconds(deletionGracePeriodDays * 24L * 60 * 60);

        // Find drivers eligible for permanent deletion
        List<Driver> driversToDelete = driverRepository.findDriversForPermanentDeletion(cutoffDate);

        if (driversToDelete.isEmpty()) {
            log.info("No drivers found eligible for permanent deletion");
            return;
        }

        log.info("Found {} driver(s) eligible for permanent deletion", driversToDelete.size());

        int successCount = 0;
        int failureCount = 0;

        for (Driver driver : driversToDelete) {
            try {
                driverService.permanentlyDeleteDriver(driver.getPid());
                successCount++;
                log.info("Successfully permanently deleted driver: {}", driver.getPid());
            } catch (Exception e) {
                failureCount++;
                log.error("Failed to permanently delete driver: {}", driver.getPid(), e);
            }
        }

        log.info("Completed scheduled deletion job. Success: {}, Failures: {}", successCount, failureCount);
    }
}

