package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.RegistrationStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RegistrationStepRepository extends JpaRepository<RegistrationStep, Long> {

    Optional<RegistrationStep> findByPid(String stepId);

}

