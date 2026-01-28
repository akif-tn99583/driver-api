package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.PendingFleetCreation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PendingFleetCreationRepository extends JpaRepository<PendingFleetCreation, Long> {
    // List<PendingFleetCreation> findByStatus(String status);
}
