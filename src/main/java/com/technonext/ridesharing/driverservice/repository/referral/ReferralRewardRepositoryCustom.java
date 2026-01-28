package com.technonext.ridesharing.driverservice.repository.referral;

import java.math.BigDecimal;

public interface ReferralRewardRepositoryCustom {
    BigDecimal sumTotalEarningsByReferrer(String referrerDriverPid);
    String findCurrencyByReferrer(String referrerDriverPid);
}