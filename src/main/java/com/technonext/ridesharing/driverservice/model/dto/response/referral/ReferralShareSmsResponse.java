package com.technonext.ridesharing.driverservice.model.dto.response.referral;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReferralShareSmsResponse {
    private String smsBody;
}
