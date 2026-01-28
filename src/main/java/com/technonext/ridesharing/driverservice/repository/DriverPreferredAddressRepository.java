package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.DriverPreferredAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DriverPreferredAddressRepository extends JpaRepository<DriverPreferredAddress, Long> {
    
    List<DriverPreferredAddress> findByDriverId(String driverId);
    
    Optional<DriverPreferredAddress> findByDriverIdAndAddressId(String driverId, UUID addressId);
    
    List<DriverPreferredAddress> findByDriverIdAndResetFalse(String driverId);
    
    @Modifying
    @Query("UPDATE DriverPreferredAddress dpa SET dpa.reset = true, dpa.resetAt = :resetAt WHERE dpa.driverId = :driverId AND dpa.reset = false")
    void resetAllByDriverId(@Param("driverId") String driverId, @Param("resetAt") LocalDateTime resetAt);
    
    void deleteByDriverId(String driverId);
}
