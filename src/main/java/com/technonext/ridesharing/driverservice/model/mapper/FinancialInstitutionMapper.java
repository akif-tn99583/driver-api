package com.technonext.ridesharing.driverservice.model.mapper;

import com.technonext.ridesharing.driverservice.model.dto.internal.FinancialInstitutionDTO;
import com.technonext.ridesharing.driverservice.model.entity.FinancialInstitution;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FinancialInstitutionMapper {

    @Mapping(source = "pid", target = "institutionId")
    FinancialInstitutionDTO toFinancialInstitutionDto(FinancialInstitution financialInstitution);
}
