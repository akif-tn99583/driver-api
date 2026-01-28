package com.technonext.ridesharing.driverservice.model.dto.response;

import com.technonext.ridesharing.driverservice.model.enums.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DriverAccountStatusResponse {
    private DriverAccountStatus accountStatus;
    private DriverRegistrationDTO registrationDTO;
    private String driverId;
    private String fullName;
    private String profilePictureUrl;
    private Integer profilePictureVersion;
    private Double rating;
    private String cityCode;
    private String cityName;
    private String serviceTypeCode;
    private String serviceTypeName;
}