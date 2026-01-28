package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.DriverVerificationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DriverVerificationHistoryRepository extends JpaRepository<DriverVerificationHistory, Long> {
    Optional<DriverVerificationHistory> findByDriverId(String driverId);
}
