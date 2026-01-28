package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.DriverIdentity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverIdentityRepository extends JpaRepository<DriverIdentity, Long> {
    Optional<DriverIdentity> findByDriverId(String driverId);
    Optional<DriverIdentity> findFirstByDriverIdOrderByVersionDesc(String driverId);

    @Query("SELECT MAX(d.version) FROM DriverIdentity d WHERE d.driverId = :driverId")
    Optional<Integer> findMaxVersionByDriverId(@Param("driverId") String driverId);

    List<DriverIdentity> findAllByDriverIdOrderByVersionDesc(String driverId);

    Optional<DriverIdentity> findTopByDriverIdOrderByCreatedAtDesc(String driverId);
}
