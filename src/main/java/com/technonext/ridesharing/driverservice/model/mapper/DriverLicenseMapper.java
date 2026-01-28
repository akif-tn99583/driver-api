package com.technonext.ridesharing.driverservice.model.mapper;

import com.technonext.ridesharing.driverservice.model.dto.internal.DriverLicenseDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverLicenseResponse;
import com.technonext.ridesharing.driverservice.model.entity.DriverLicense;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DriverLicenseMapper {

    @Mapping(source = "pid", target = "licenseId")
    DriverLicenseDTO convertToDto(DriverLicense driverLicense);

    DriverLicense convertToEntity(DriverLicenseDTO driverLicenseDTO);

    DriverLicenseResponse toResponse(DriverLicense license);
}