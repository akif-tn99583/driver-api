package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.constant.MessageConstants;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.ReferralStatusDictionary;
import com.technonext.ridesharing.driverservice.model.dto.request.referral.ReferralShareSmsRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.ApiResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.referral.ReferralShareSmsResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.referral.ReferralSummaryResponse;
import com.technonext.ridesharing.driverservice.model.enums.ReferralStatus;
import com.technonext.ridesharing.driverservice.repository.referral.ReferralRepository;
import com.technonext.ridesharing.driverservice.repository.referral.ReferralRewardRepository;
import com.technonext.ridesharing.driverservice.security.util.SecurityUtils;
import com.technonext.ridesharing.driverservice.service.ReferralService;
import com.technonext.ridesharing.driverservice.util.ResponseUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ReferralServiceImpl implements ReferralService {

    private final ReferralRepository referralRepository;
    private final ReferralRewardRepository referralRewardRepository;
    private final SecurityUtils securityUtils;
    

    @Override
    public ApiResponse<ReferralSummaryResponse> getSummary() {
        String referrerDriverPid = securityUtils.getCurrentDriverId();

        long registered = referralRepository.countByReferrerDriverIdAndStatus(referrerDriverPid, ReferralStatus.REGISTERED);
        long ongoing = referralRepository.countByReferrerDriverIdAndStatus(referrerDriverPid, ReferralStatus.ONGOING);
        long inactive = referralRepository.countByReferrerDriverIdAndStatus(referrerDriverPid, ReferralStatus.INACTIVE);
        long completed = referralRepository.countByReferrerDriverIdAndStatus(referrerDriverPid, ReferralStatus.COMPLETED);

        BigDecimal total = referralRewardRepository.sumTotalEarningsByReferrer(referrerDriverPid);
        String currency = referralRewardRepository.findCurrencyByReferrer(referrerDriverPid);
        if (currency == null) {
            currency = "BDT"; // Default fallback
        }

        ReferralSummaryResponse summary = ReferralSummaryResponse.builder()
                .registered(registered)
                .ongoing(ongoing)
                .inactive(inactive)
                .completed(completed)
                .totalReferralEarnings(total)
                .referralEarningsCurrency(currency)
                .build();

        return ResponseUtils.buildResponse(
                ReferralStatusDictionary.REFERRAL_SUMMARY_SUCCESS.getStatusCode(),
                ReferralStatusDictionary.REFERRAL_SUMMARY_SUCCESS.getMessage(),
                summary
        );
    }

    @Override
    public ApiResponse<ReferralShareSmsResponse> shareSmsLink(ReferralShareSmsRequest request) {
        String referralCode = request.getReferralCode();
        String smsBody = generateSmsBody(referralCode);

        ReferralShareSmsResponse response = ReferralShareSmsResponse.builder()
                .smsBody(smsBody)
                .build();

        return ResponseUtils.buildResponse(
                ReferralStatusDictionary.REFERRAL_SMS_LINK_SUCCESS.getStatusCode(),
                ReferralStatusDictionary.REFERRAL_SMS_LINK_SUCCESS.getMessage(),
                response
        );
    }

    private String generateSmsBody(String referralCode) {
        return MessageConstants.Referrals.SMS_TEMPLATE
                .replace("{referralCode}", referralCode)
                .replace("{appDownloadUrl}", MessageConstants.Referrals.APP_DOWNLOAD_URL);
    }
}