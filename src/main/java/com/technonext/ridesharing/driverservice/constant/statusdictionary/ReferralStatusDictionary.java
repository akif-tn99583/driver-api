package com.technonext.ridesharing.driverservice.constant.statusdictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReferralStatusDictionary {

    REFERRAL_SUMMARY_SUCCESS(   "101-009-0001-0", "Referral summary fetched successfully"),
    REFERRAL_SMS_LINK_SUCCESS(  "101-009-0002-0", "Referral SMS link generated successfully");

    private final String statusCode;
    private final String message;
}