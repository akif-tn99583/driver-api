package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.DevicePermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DevicePermissionRepository extends JpaRepository<DevicePermission, Long> {
    Optional<DevicePermission> findByDriverId(String driverId);
}
