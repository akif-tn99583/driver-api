package com.technonext.ridesharing.driverservice.model.dto.request;

import com.technonext.ridesharing.driverservice.model.enums.VerificationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class IdentityVerificationRequest {
    @NotBlank
    private String identityId;

    @NotBlank
    private String driverId;

    @NotNull
    private VerificationStatus status;

    private String verificationNotes;
}

