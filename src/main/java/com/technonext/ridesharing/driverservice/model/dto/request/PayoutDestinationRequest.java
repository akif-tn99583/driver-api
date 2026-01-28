package com.technonext.ridesharing.driverservice.model.dto.request;

import com.technonext.ridesharing.driverservice.annotation.ValidMobileNumber;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PayoutDestinationRequest {
    @NotBlank(message = "Payment method ID is required")
    private String paymentMethodId; // PM1001 (bKash), PM1002 (Nagad), PM1005 (Bank Transfer)

    @Size(max = 100, message = "Account holder name cannot exceed 100 characters")
    private String accountHolderName;

    private boolean isPrimary = true;

    // =================== Mobile Wallet Fields (bKash, Nagad, Upay, Rocket) ===================

    @ValidMobileNumber(allowNull = true)
    private String mobileNumber; // Required for mobile wallets

    // =================== Bank Account Fields ===================

    private String financialInstitutionId; // FI1001, FI1002, etc. - Required for bank accounts
    private String institutionBranchId;    // BR1001, BR1002, etc. - Required for bank accounts
    private String geographicRegionId;     // GR1001, GR1002, etc. - Required for bank accounts

    @Size(min = 5, max = 20, message = "Account number must be between 5 and 20 characters")
    private String accountNumber; // Required for bank accounts

    private String routingNumber; // Optional for bank accounts
}
