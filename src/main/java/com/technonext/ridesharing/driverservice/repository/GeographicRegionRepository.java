package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.GeographicRegion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GeographicRegionRepository extends JpaRepository<GeographicRegion, Long> {
    List<GeographicRegion> findByCountryCodeAndIsActiveTrueOrderByRegionNameAsc(String countryCode);
}
