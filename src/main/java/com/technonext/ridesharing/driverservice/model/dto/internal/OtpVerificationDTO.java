package com.technonext.ridesharing.driverservice.model.dto.internal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class OtpVerificationDTO {
    private final String driverIdentifierHash;
    private final String deviceIdentifierHash;
    private final String otp;
}