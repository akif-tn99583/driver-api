package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.DriverLicense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverLicenseRepository extends JpaRepository<DriverLicense, Long> {
    Optional<DriverLicense> findByDriverId(String driverId);
    Optional<DriverLicense> findFirstByDriverIdOrderByVersionDesc(String driverId);

    @Query("SELECT MAX(dl.version) FROM DriverLicense dl WHERE dl.driverId = :driverId")
    Optional<Integer> findMaxVersionByDriverId(@Param("driverId") String driverId);

    List<DriverLicense> findAllByDriverIdOrderByVersionDesc(String driverId);

    Optional<DriverLicense> findTopByDriverIdOrderByCreatedAtDesc(String driverId);
}
