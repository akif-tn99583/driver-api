package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.model.dto.request.referral.ReferralShareSmsRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.ApiResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.referral.ReferralShareSmsResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.referral.ReferralSummaryResponse;

public interface ReferralService {

    ApiResponse<ReferralSummaryResponse> getSummary();

    ApiResponse<ReferralShareSmsResponse> shareSmsLink(ReferralShareSmsRequest request);
}