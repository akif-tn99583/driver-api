package com.technonext.ridesharing.driverservice.repository.referral;

import com.technonext.ridesharing.driverservice.model.enums.ReferralStatus;

public interface ReferralRepositoryCustom {
    long countByReferrerDriverIdAndStatus(String referrerDriverId, ReferralStatus status);
}
