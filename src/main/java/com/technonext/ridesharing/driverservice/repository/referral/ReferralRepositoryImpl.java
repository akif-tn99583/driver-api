package com.technonext.ridesharing.driverservice.repository.referral;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.technonext.ridesharing.driverservice.model.entity.referral.QReferral;
import com.technonext.ridesharing.driverservice.model.enums.ReferralStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Repository
@RequiredArgsConstructor
public class ReferralRepositoryImpl implements ReferralRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    @Transactional
    public long countByReferrerDriverIdAndStatus(String referrerDriverId, ReferralStatus status) {
        QReferral referral = QReferral.referral;

        // First, update expired referrals to INACTIVE if they are not completed
        updateExpiredReferralsToInactive();

        Long count = queryFactory
                .select(referral.count())
                .from(referral)
                .where(referral.referrerDriverId.eq(referrerDriverId)
                        .and(referral.status.eq(status)))
                .fetchOne();

        return count != null ? count : 0L;
    }

    private void updateExpiredReferralsToInactive() {
        QReferral referral = QReferral.referral;
        Instant now = Instant.now();

        queryFactory
                .update(referral)
                .set(referral.status, ReferralStatus.INACTIVE)
                .where(referral.expiryTimestamp.isNotNull()
                        .and(referral.expiryTimestamp.lt(now))
                        .and(referral.status.ne(ReferralStatus.COMPLETED))
                        .and(referral.status.ne(ReferralStatus.INACTIVE)))
                .execute();
    }
}
