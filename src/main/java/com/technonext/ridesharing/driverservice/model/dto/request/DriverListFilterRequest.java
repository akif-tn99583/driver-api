package com.technonext.ridesharing.driverservice.model.dto.request;

import com.technonext.ridesharing.driverservice.model.enums.AccountStatus;
import com.technonext.ridesharing.driverservice.model.enums.RegistrationStatus;
import lombok.Builder;

@Builder
public record DriverListFilterRequest(
        String mobileNumber,
        String name,
        AccountStatus accountStatus,
        RegistrationStatus registrationStatus,
        String city
) {
}