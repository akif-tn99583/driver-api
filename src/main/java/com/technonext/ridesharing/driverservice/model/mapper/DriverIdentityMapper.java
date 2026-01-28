package com.technonext.ridesharing.driverservice.model.mapper;

import com.technonext.ridesharing.driverservice.model.dto.internal.DriverAdditionalIdentityDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.DriverIdentityDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverAdditionalIdentityResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverIdentityResponse;
import com.technonext.ridesharing.driverservice.model.entity.DriverAdditionalIdentity;
import com.technonext.ridesharing.driverservice.model.entity.DriverIdentity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DriverIdentityMapper {

    @Mapping(source = "pid", target = "identityId")
    DriverIdentityDTO convertToDto(DriverIdentity driverIdentity);

    @Mapping(source = "pid", target = "identityId")
    DriverAdditionalIdentityDTO convertToDto(DriverAdditionalIdentity driverAdditionalIdentity);

    DriverIdentity convertToEntity(DriverIdentityDTO driverIdentity);

    DriverAdditionalIdentity convertToEntity(DriverAdditionalIdentityDTO driverAdditionalIdentity);

    DriverIdentityResponse toResponse(DriverIdentity identity);

    DriverAdditionalIdentityResponse toResponse(DriverAdditionalIdentity identity);
}
