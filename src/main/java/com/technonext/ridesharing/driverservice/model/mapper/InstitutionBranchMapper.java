package com.technonext.ridesharing.driverservice.model.mapper;

import com.technonext.ridesharing.driverservice.model.dto.internal.InstitutionBranchDTO;
import com.technonext.ridesharing.driverservice.model.entity.InstitutionBranch;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InstitutionBranchMapper {
    @Mapping(source = "pid", target = "branchId")
    InstitutionBranchDTO toDto(InstitutionBranch institutionBranch);
}
