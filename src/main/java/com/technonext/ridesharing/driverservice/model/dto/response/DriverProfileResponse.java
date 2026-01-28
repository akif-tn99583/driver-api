package com.technonext.ridesharing.driverservice.model.dto.response;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
//@JsonInclude(JsonInclude.Include.NON_NULL)
public class DriverProfileResponse {
    private String driverId;

    private String fullName;

    private Double rating;

    private String profilePictureUrl;

    private Integer profilePictureVersion;

    private String mobileNumber;

    private boolean mobileNumberVerified;

    private String email;

    private boolean emailVerified;

    private String accountStatus;

    private boolean googleAccountLinked;

    private boolean facebookAccountLinked;

    private DriverIdentityResponseDTO driverIdentity;

    private DriverLicenseResponseDTO driverLicense;

    private DriverAdditionalIdentityResponseDTO driverAdditionalIdentity;
}
