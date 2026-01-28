package com.technonext.ridesharing.driverservice.model.dto.internal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayoutDestinationDTO {
    private String destinationId;
    private String driverId;
    private String paymentMethodId;
    private Boolean isPrimary;
    private Boolean isActive;

    // Mobile Wallet Details
    private String mobileNumber;
    private String maskedMobileNumber; // ****1234

    // Bank Account Details
    private String financialInstitutionId;
    private String institutionBranchId;
    private String geographicRegionId;
    private String accountNumber;
    private String maskedAccountNumber; // ****1234
    private String accountHolderName;
    private String routingNumber;

    // Audit fields
    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
}
