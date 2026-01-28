package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.DriverAdditionalIdentity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverAdditionalIdentityRepository extends JpaRepository<DriverAdditionalIdentity, Long> {
    Optional<DriverAdditionalIdentity> findIdentityByDriverId(String driverId);
    Optional<DriverAdditionalIdentity> findFirstByDriverIdOrderByVersionDesc(String driverId);
    @Query("SELECT MAX(d.version) FROM DriverAdditionalIdentity d WHERE d.driverId = :driverId")
    Optional<Integer> findMaxVersionByDriverId(@Param("driverId") String driverId);

    List<DriverAdditionalIdentity> findAllByDriverIdOrderByVersionDesc(String driverId);

    Optional<DriverAdditionalIdentity> findTopByDriverIdOrderByCreatedAtDesc(String driverId);
}
