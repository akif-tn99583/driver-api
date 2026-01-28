package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.InstitutionBranch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InstitutionBranchRepository extends JpaRepository<InstitutionBranch, Long> {
    List<InstitutionBranch> findByInstitutionIdAndRegionIdAndIsActiveTrueOrderByBranchNameAsc(String institutionId, String regionId);

}
