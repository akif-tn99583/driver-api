package com.technonext.ridesharing.driverservice.model.dto.internal;

import com.technonext.ridesharing.driverservice.annotation.ValidMobileNumber;
import com.technonext.ridesharing.driverservice.annotation.ValidName;
import com.technonext.ridesharing.driverservice.constant.MessageConstants;
import com.technonext.ridesharing.driverservice.model.enums.IdentityType;
import com.technonext.ridesharing.driverservice.model.enums.RelationType;
import com.technonext.ridesharing.driverservice.model.enums.VerificationStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverAdditionalIdentityDTO {
    private String identityId;
    private String driverId;
    @ValidName
    private String name;
    @NotBlank
    private String identityNumber;
    @NotBlank
    private IdentityType identityType;
    @NotBlank(message = MessageConstants.Validation.MOBILE_NUMBER_REQUIRED)
    @ValidMobileNumber
    private String mobileNumber;
    private RelationType relationType;
    private String identityFrontPath;
    private String identityBackPath;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private String issuingAuthority;
    @Builder.Default
    private VerificationStatus verificationStatus = VerificationStatus.NOT_VERIFIED;
    private String verificationNotes;
    private String verifiedBy;
    private Instant verifiedAt;
    private Integer version;
}