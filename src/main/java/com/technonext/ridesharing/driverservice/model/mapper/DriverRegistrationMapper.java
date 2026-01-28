package com.technonext.ridesharing.driverservice.model.mapper;

import com.technonext.ridesharing.driverservice.model.dto.response.DriverRegistrationDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.RegistrationStepDTO;
import com.technonext.ridesharing.driverservice.model.entity.DriverRegistration;
import com.technonext.ridesharing.driverservice.model.entity.RegistrationStep;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DriverRegistrationMapper {

    @Mapping(source = "pid", target = "registrationId")
    DriverRegistrationDTO toDriverRegistrationDTO(DriverRegistration driverRegistration);

    @Mapping(source = "pid", target = "stepId")
    RegistrationStepDTO toDto(RegistrationStep step);
}
