package com.technonext.ridesharing.driverservice.model.dto.internal;

import com.technonext.ridesharing.driverservice.model.dto.response.DriverRegistrationDTO;
import com.technonext.ridesharing.driverservice.model.enums.*;
import com.technonext.ridesharing.driverservice.annotation.ValidMobileNumber;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverDTO {
    private String driverId;

    @Size(max = 5)
    private String countryCode;

    @ValidMobileNumber
    private String mobileNumber;

    @Email
    @Size(max = 100)
    private String email;

    @Size(max = 100)
    private String name;

    private String profilePicturePath;
    private String profilePictureUrl;
    private Integer profilePictureVersion;

    private String cityCode;
    private String cityName;

    private String serviceTypeCode;

    private String serviceTypeName;

    private DriverAccountStatus accountStatus;

//    private String usedReferralCode;

    private Double rating;

    private DriverRegistrationDTO registrationDTO;

}
