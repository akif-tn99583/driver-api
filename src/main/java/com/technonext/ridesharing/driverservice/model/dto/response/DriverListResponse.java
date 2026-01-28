package com.technonext.ridesharing.driverservice.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.ridesharing.driverservice.model.enums.AccountStatus;
import com.technonext.ridesharing.driverservice.model.enums.RegistrationStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DriverListResponse {

    private String pid;

    @JsonProperty("mobile_number")
    private String mobileNumber;
    private String email;
    private String name;

    private AccountStatus accountStatus;
    private RegistrationStatus registrationStatus;

}
