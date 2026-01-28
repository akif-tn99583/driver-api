package com.technonext.ridesharing.driverservice.repository.referral;

import com.technonext.ridesharing.driverservice.model.entity.referral.ReferralReward;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReferralRewardRepository extends JpaRepository<ReferralReward, Long>, ReferralRewardRepositoryCustom {
}
