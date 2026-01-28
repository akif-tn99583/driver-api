package com.technonext.ridesharing.driverservice.model.dto.response.referral;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ReferralSummaryResponse {
    private long registered;
    private long ongoing;
    private long inactive;
    private long completed;
    private BigDecimal totalReferralEarnings;
    private String referralEarningsCurrency;
}


