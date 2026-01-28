package com.technonext.ridesharing.driverservice.model.dto.request.referral;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReferralShareSmsRequest {
    
    @NotBlank(message = "Referral code is required")
    private String referralCode;
}

