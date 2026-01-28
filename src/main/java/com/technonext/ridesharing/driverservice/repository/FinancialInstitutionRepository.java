package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.FinancialInstitution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FinancialInstitutionRepository  extends JpaRepository<FinancialInstitution, Long> {
    List<FinancialInstitution> findAllByCountryCode(String countryCode);
}
