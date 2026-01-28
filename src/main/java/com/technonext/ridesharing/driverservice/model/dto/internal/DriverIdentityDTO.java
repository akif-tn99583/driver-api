package com.technonext.ridesharing.driverservice.model.dto.internal;

import com.technonext.ridesharing.driverservice.model.enums.IdentityType;
import com.technonext.ridesharing.driverservice.model.enums.VerificationStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverIdentityDTO {
    private String identityId;
    @NotBlank
    private String driverId;
    @NotBlank
    private String identityNumber;
    @NotBlank
    private IdentityType identityType;
    private String identityFrontPath;
    private String identityBackPath;
    private LocalDate issueDate;
    @NotBlank
    private LocalDate expiryDate;
    private String issuingAuthority;
    private VerificationStatus verificationStatus;
    private String verificationNotes;
    private String verifiedBy;
    private Instant verifiedAt;
    private Integer version;
}
