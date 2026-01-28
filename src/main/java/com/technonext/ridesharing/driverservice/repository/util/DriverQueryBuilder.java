package com.technonext.ridesharing.driverservice.repository.util;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import com.technonext.ridesharing.driverservice.model.entity.QDriver;
import com.technonext.ridesharing.driverservice.model.enums.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Simplified Driver Query Builder
 *
 * Provides query building methods for filtering Driver entities.
 */
public class DriverQueryBuilder {

    private static final QDriver qDriver = QDriver.driver;
    private final BooleanBuilder whereClause = new BooleanBuilder();

    private DriverQueryBuilder() {}

    public static DriverQueryBuilder create() {
        return new DriverQueryBuilder();
    }

    // ===================================================================
    // CORE SEARCH METHODS
    // ===================================================================

    /**
     * Search across name, email, mobile number, and referral code
     */
    public DriverQueryBuilder searchTerm(String searchTerm) {
        if (isNotEmpty(searchTerm)) {
            BooleanBuilder searchBuilder = new BooleanBuilder();
            searchBuilder.or(qDriver.fullName.containsIgnoreCase(searchTerm))
                    .or(qDriver.email.containsIgnoreCase(searchTerm))
                    .or(qDriver.mobileNumber.contains(searchTerm))
                    .or(qDriver.referralCode.containsIgnoreCase(searchTerm));
            whereClause.and(searchBuilder);
        }
        return this;
    }

    public DriverQueryBuilder accountStatus(AccountStatus status) {
        if (status != null) {
            whereClause.and(qDriver.accountStatus.eq(status));
        }
        return this;
    }

    public DriverQueryBuilder suspensionStatus(SuspensionStatus status) {
        if (status != null) {
            whereClause.and(qDriver.suspensionStatus.eq(status));
        }
        return this;
    }

    public DriverQueryBuilder subscriptionStatus(SubscriptionStatus status) {
        if (status != null) {
            whereClause.and(qDriver.subscriptionStatus.eq(status));
        }
        return this;
    }

    public DriverQueryBuilder registrationStatus(RegistrationStatus status) {
        if (status != null) {
            whereClause.and(qDriver.registrationStatus.eq(status));
        }
        return this;
    }

    public DriverQueryBuilder availabilityStatus(AvailabilityStatus status) {
        if (status != null) {
            whereClause.and(qDriver.availabilityStatus.eq(status));
        }
        return this;
    }

    public DriverQueryBuilder serviceType(String code) {
        if (isNotEmpty(code)) {
            whereClause.and(qDriver.serviceTypeCode.eq(code));
        }
        return this;
    }

    public DriverQueryBuilder city(String cityCode) {
        if (isNotEmpty(cityCode)) {
            whereClause.and(qDriver.cityCode.eq(cityCode));
        }
        return this;
    }

    public DriverQueryBuilder countryCode(String countryCode) {
        if (isNotEmpty(countryCode)) {
            whereClause.and(qDriver.countryCode.eq(countryCode));
        }
        return this;
    }

    public DriverQueryBuilder licenseRequired(Boolean licenseRequired) {
        if (licenseRequired != null) {
            whereClause.and(qDriver.licenseRequired.eq(licenseRequired));
        }
        return this;
    }

    public DriverQueryBuilder createdBetween(Instant start, Instant end) {
        if (start != null) {
            whereClause.and(qDriver.createdAt.after(start));
        }
        if (end != null) {
            whereClause.and(qDriver.createdAt.before(end));
        }
        return this;
    }

    public DriverQueryBuilder olderThan(int days) {
        Instant cutoff = Instant.now().minus(days, ChronoUnit.DAYS);
        whereClause.and(qDriver.createdAt.before(cutoff));
        return this;
    }

    public DriverQueryBuilder createdInLastDays(int days) {
        Instant cutoff = Instant.now().minus(days, ChronoUnit.DAYS);
        whereClause.and(qDriver.createdAt.after(cutoff));
        return this;
    }

    public DriverQueryBuilder emailDomain(String domain) {
        if (isNotEmpty(domain)) {
            whereClause.and(qDriver.email.endsWith("@" + domain));
        }
        return this;
    }

    public DriverQueryBuilder email(String email) {
        if (isNotEmpty(email)) {
            whereClause.and(qDriver.email.eq(email));
        }
        return this;
    }

    public DriverQueryBuilder mobileNumber(String mobileNumber) {
        if (isNotEmpty(mobileNumber)) {
            whereClause.and(qDriver.mobileNumber.eq(mobileNumber));
        }
        return this;
    }

    public DriverQueryBuilder referralCode(String referralCode) {
        if (isNotEmpty(referralCode)) {
            whereClause.and(qDriver.referralCode.eq(referralCode));
        }
        return this;
    }

    public DriverQueryBuilder usedReferralCode(String code) {
        if (isNotEmpty(code)) {
            whereClause.and(qDriver.usedReferralCode.eq(code));
        }
        return this;
    }

    public DriverQueryBuilder excludePid(String pid) {
        if (isNotEmpty(pid)) {
            whereClause.and(qDriver.pid.ne(pid));
        }
        return this;
    }

    public DriverQueryBuilder and(Predicate predicate) {
        if (predicate != null) {
            whereClause.and(predicate);
        }
        return this;
    }

    public DriverQueryBuilder or(Predicate predicate) {
        if (predicate != null) {
            whereClause.or(predicate);
        }
        return this;
    }

    public BooleanBuilder build() {
        return whereClause;
    }

    public static QDriver getQDriver() {
        return qDriver;
    }

    private boolean isNotEmpty(String val) {
        return val != null && !val.trim().isEmpty();
    }
}
