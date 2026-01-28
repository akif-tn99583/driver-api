package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.DriverRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface DriverRegistrationRepository extends JpaRepository<DriverRegistration, Long> {
    Optional<DriverRegistration> findByDriverId(String driverId);
}

