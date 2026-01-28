package com.technonext.ridesharing.driverservice.repository.impl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;
import com.querydsl.core.types.dsl.ComparableExpressionBase;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.technonext.ridesharing.driverservice.model.entity.Driver;
import com.technonext.ridesharing.driverservice.model.entity.QDriver;
import com.technonext.ridesharing.driverservice.model.enums.AccountStatus;
import com.technonext.ridesharing.driverservice.model.enums.AvailabilityStatus;
import com.technonext.ridesharing.driverservice.repository.custom.DriverCustomRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.*;

@Repository
@Log4j2
public class DriverRepositoryImpl extends BaseRepositoryImpl<Driver, QDriver> implements DriverCustomRepository {

    private static final QDriver qDriver = QDriver.driver;

    public DriverRepositoryImpl(JPAQueryFactory queryFactory) {
        super(queryFactory);
    }

    @Override
    protected QDriver getQEntity() {
        return qDriver;
    }

    @Override
    protected Map<String, ComparableExpressionBase<?>> getSortFieldMapping() {
        Map<String, ComparableExpressionBase<?>> map = new HashMap<>();
        map.put("fullname", qDriver.fullName);
        map.put("email", qDriver.email);
        map.put("mobilenumber", qDriver.mobileNumber);
        map.put("countrycode", qDriver.countryCode);
        map.put("accountstatus", qDriver.accountStatus);
        map.put("citycode", qDriver.cityCode);
        map.put("servicetypecode", qDriver.serviceTypeCode);
        map.put("createdat", qDriver.createdAt);
        map.put("updatedat", qDriver.updatedAt);
        return map;
    }

    @Override
    protected ComparableExpressionBase<?> getDefaultOrderField() {
        return qDriver.createdAt;
    }

    // ===============================
    // Basic CRUD & Lookup
    // ===============================

    @Override
    public Page<Driver> findByIds(List<Long> driverIds, Pageable pageable) {
        BooleanBuilder where = new BooleanBuilder();
        if (driverIds != null && !driverIds.isEmpty()) {
            where.and(qDriver.id.in(driverIds));
        }
        return executePagedQuery(where, pageable);
    }

    @Override
    public Page<Driver> findByCityAndServiceType(String cityCode, String serviceTypeCode, Pageable pageable) {
        BooleanBuilder where = new BooleanBuilder();
        if (cityCode != null && !cityCode.isBlank()) where.and(qDriver.cityCode.eq(cityCode));
        if (serviceTypeCode != null && !serviceTypeCode.isBlank()) where.and(qDriver.serviceTypeCode.eq(serviceTypeCode));
        return executePagedQuery(where, pageable);
    }

    @Override
    public Page<Driver> findByAccountStatus(String accountStatus, Pageable pageable) {
        BooleanBuilder where = new BooleanBuilder();
        if (accountStatus != null && !accountStatus.isBlank()) where.and(qDriver.accountStatus.eq(AccountStatus.valueOf(accountStatus)));
        return executePagedQuery(where, pageable);
    }

    @Override
    public List<Driver> findByAvailabilityStatus(String availabilityStatus) {
        BooleanBuilder where = new BooleanBuilder();
        if (availabilityStatus != null && !availabilityStatus.isBlank()) where.and(qDriver.availabilityStatus.eq(AvailabilityStatus.valueOf(availabilityStatus)));
        return executeQuery(where);
    }

    @Override
    public Optional<Driver> findByReferralCode(String referralCode) {
        if (referralCode == null || referralCode.isBlank()) return Optional.empty();
        Driver driver = queryFactory.selectFrom(qDriver)
                .where(qDriver.referralCode.eq(referralCode))
                .fetchFirst();
        return Optional.ofNullable(driver);
    }

    @Override
    public Page<Driver> searchDrivers(String cityCode, String serviceTypeCode, String accountStatus, String availabilityStatus, Pageable pageable) {
        BooleanBuilder where = new BooleanBuilder();
        if (cityCode != null && !cityCode.isBlank()) where.and(qDriver.cityCode.eq(cityCode));
        if (serviceTypeCode != null && !serviceTypeCode.isBlank()) where.and(qDriver.serviceTypeCode.eq(serviceTypeCode));
        if (accountStatus != null && !accountStatus.isBlank()) where.and(qDriver.accountStatus.eq(AccountStatus.valueOf(accountStatus)));
        if (availabilityStatus != null && !availabilityStatus.isBlank()) where.and(qDriver.availabilityStatus.eq(AvailabilityStatus.valueOf(availabilityStatus)));
        return executePagedQuery(where, pageable);
    }

    // ===============================
    // Unique Validation
    // ===============================

    @Override
    public boolean existsByEmailExcludingDriver(String email, String excludePid) {
        BooleanBuilder where = new BooleanBuilder();
        if (email != null && !email.isBlank()) where.and(qDriver.email.eq(email));
        if (excludePid != null && !excludePid.isBlank()) where.and(qDriver.pid.ne(excludePid));
        return executeExistsQuery(where);
    }

    @Override
    public boolean existsByMobileNumberExcludingDriver(String mobileNumber, String excludePid) {
        BooleanBuilder where = new BooleanBuilder();
        if (mobileNumber != null && !mobileNumber.isBlank()) where.and(qDriver.mobileNumber.eq(mobileNumber));
        if (excludePid != null && !excludePid.isBlank()) where.and(qDriver.pid.ne(excludePid));
        return executeExistsQuery(where);
    }

    @Override
    public boolean existsByReferralCodeExcludingDriver(String referralCode, String excludePid) {
        BooleanBuilder where = new BooleanBuilder();
        if (referralCode != null && !referralCode.isBlank()) where.and(qDriver.referralCode.eq(referralCode));
        if (excludePid != null && !excludePid.isBlank()) where.and(qDriver.pid.ne(excludePid));
        return executeExistsQuery(where);
    }

    // ===============================
    // Profile & Verification
    // ===============================

    @Override
    public Page<Driver> findRecentlyRegisteredDrivers(Instant registeredAfter, Pageable pageable) {
        BooleanBuilder where = new BooleanBuilder();
        if (registeredAfter != null) where.and(qDriver.createdAt.after(registeredAfter));
        return executePagedQuery(where, pageable);
    }

    @Override
    public Page<Driver> findDriversByNamePattern(String namePattern, String accountStatus, Pageable pageable) {
        BooleanBuilder where = new BooleanBuilder();
        if (accountStatus != null && !accountStatus.isBlank()) where.and(qDriver.accountStatus.eq(AccountStatus.valueOf(accountStatus)));
        if (namePattern != null && !namePattern.isBlank()) where.and(qDriver.fullName.containsIgnoreCase(namePattern));
        return executePagedQuery(where, pageable);
    }

    @Override
    public Optional<Driver> findByMobileNumberFlexible(String mobileNumber, String countryCode) {
        if (mobileNumber == null || mobileNumber.isBlank()) return Optional.empty();
        String cleaned = mobileNumber.replaceAll("\\D", "");

        BooleanBuilder where = new BooleanBuilder();
        where.or(qDriver.mobileNumber.eq(mobileNumber));
        if (!cleaned.isEmpty()) where.or(qDriver.mobileNumber.contains(cleaned));
        if (countryCode != null && !countryCode.isBlank()) where.and(qDriver.countryCode.eq(countryCode));

        Driver driver = queryFactory.selectFrom(qDriver).where(where).fetchFirst();
        return Optional.ofNullable(driver);
    }

    // ===============================
    // Referral System
    // ===============================

    @Override
    public List<Driver> findDriversByUsedReferralCode(String referralCode) {
        if (referralCode == null || referralCode.isBlank()) return List.of();
        BooleanBuilder where = new BooleanBuilder().and(qDriver.usedReferralCode.eq(referralCode));
        return executeQuery(where);
    }

    @Override
    public Page<Driver> findDriversWithUnusedReferralCodes(Pageable pageable) {
        List<String> usedCodes = queryFactory
                .select(qDriver.usedReferralCode)
                .from(qDriver)
                .where(qDriver.usedReferralCode.isNotNull())
                .distinct()
                .fetch();

        BooleanBuilder where = new BooleanBuilder();
        where.and(qDriver.referralCode.isNotNull());
        if (!usedCodes.isEmpty()) where.and(qDriver.referralCode.notIn(usedCodes));

        return executePagedQuery(where, pageable);
    }

    @Override
    public Long countReferralsByCode(String referralCode) {
        if (referralCode == null || referralCode.isBlank()) return 0L;
        BooleanBuilder where = new BooleanBuilder().and(qDriver.usedReferralCode.eq(referralCode));
        return executeCountQuery(where);
    }

    // ===============================
    // Analytics & Reporting
    // ===============================

    @Override
    public Long countDriversByAccountStatus(String accountStatus) {
        BooleanBuilder where = new BooleanBuilder();
        if (accountStatus != null && !accountStatus.isBlank()) where.and(qDriver.accountStatus.eq(AccountStatus.valueOf(accountStatus)));
        return executeCountQuery(where);
    }

    @Override
    public Long countDriversByCountryCode(String countryCode) {
        BooleanBuilder where = new BooleanBuilder();
        if (countryCode != null && !countryCode.isBlank()) where.and(qDriver.countryCode.eq(countryCode));
        return executeCountQuery(where);
    }

    @Override
    public Map<String, Long> getTopCountriesByDriverCount(int limit) {
        List<Tuple> result = queryFactory
                .select(qDriver.countryCode, qDriver.count())
                .from(qDriver)
                .where(qDriver.countryCode.isNotNull())
                .groupBy(qDriver.countryCode)
                .orderBy(qDriver.count().desc())
                .limit(limit)
                .fetch();

        Map<String, Long> map = new HashMap<>();
        result.forEach(t -> map.put(t.get(qDriver.countryCode), t.get(qDriver.count())));
        return map;
    }

    @Override
    public Page<Driver> findDriversByIds(List<String> driverIds, Pageable pageable) {
        if (driverIds == null || driverIds.isEmpty()) {
            return new PageImpl<>(new ArrayList<>(), pageable, 0L);
        }

        BooleanBuilder where = new BooleanBuilder();
        where.and(qDriver.pid.in(driverIds));

        return executePagedQuery(where, pageable);
    }

}
