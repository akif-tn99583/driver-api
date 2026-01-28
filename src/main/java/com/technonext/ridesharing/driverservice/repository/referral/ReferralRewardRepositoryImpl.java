package com.technonext.ridesharing.driverservice.repository.referral;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.technonext.ridesharing.driverservice.model.entity.referral.QReferral;
import com.technonext.ridesharing.driverservice.model.entity.referral.QReferralQuestSlab;
import com.technonext.ridesharing.driverservice.model.entity.referral.QReferralReward;
import com.technonext.ridesharing.driverservice.model.enums.RewardStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
@RequiredArgsConstructor
public class ReferralRewardRepositoryImpl implements ReferralRewardRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public BigDecimal sumTotalEarningsByReferrer(String referrerDriverPid) {
        QReferralReward rr = QReferralReward.referralReward;
        QReferral r = QReferral.referral;

        BigDecimal result = queryFactory
                .select(rr.amount.sum())
                .from(rr)
                .join(r).on(r.id.eq(rr.referralId))
                .where(rr.status.eq(RewardStatus.SUCCESS)
                        .and(r.referrerDriverId.eq(referrerDriverPid)))
                .fetchOne();

        return result != null ? result : BigDecimal.ZERO;
    }

    @Override
    public String findCurrencyByReferrer(String referrerDriverPid) {
        QReferralReward rr = QReferralReward.referralReward;
        QReferral r = QReferral.referral;
        QReferralQuestSlab qs = QReferralQuestSlab.referralQuestSlab;

        return queryFactory
                .select(qs.currencyCode)
                .from(rr)
                .join(r).on(r.id.eq(rr.referralId))
                .join(qs).on(qs.id.eq(rr.slabId))
                .where(rr.status.eq(RewardStatus.SUCCESS)
                        .and(r.referrerDriverId.eq(referrerDriverPid)))
                .limit(1)
                .fetchOne();
    }
}