package com.technonext.ridesharing.driverservice.model.dto.internal;

import com.technonext.ridesharing.driverservice.model.enums.IdentityType;
import com.technonext.ridesharing.driverservice.model.enums.LicenseType;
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
public class DriverLicenseDTO {
    private String licenseId;
    @NotBlank
    private String driverId;
    @NotBlank
    private String licenseNumber;
    @NotBlank
    private LicenseType licenseType;
    private String licenseFrontPath;
    private String licenseBackPath;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private String issuingAuthority;
    private VerificationStatus verificationStatus;
    private String verificationNotes;
    private String verifiedBy;
    private Instant verifiedAt;
    private Integer version;
}
