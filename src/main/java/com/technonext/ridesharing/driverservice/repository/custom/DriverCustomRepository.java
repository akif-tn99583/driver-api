package com.technonext.ridesharing.driverservice.repository.custom;

import com.technonext.ridesharing.driverservice.model.entity.Driver;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface DriverCustomRepository {

    // ============================================================
    // BASIC SEARCH & FILTERING
    // ============================================================

    Page<Driver> findByIds(List<Long> driverIds, Pageable pageable);

    Page<Driver> searchDrivers(
            String cityCode,
            String serviceTypeCode,
            String accountStatus,
            String availabilityStatus,
            Pageable pageable
    );

    Page<Driver> findByCityAndServiceType(String cityCode, String serviceTypeCode, Pageable pageable);

    Page<Driver> findByAccountStatus(String accountStatus, Pageable pageable);

    List<Driver> findByAvailabilityStatus(String availabilityStatus);

    Optional<Driver> findByReferralCode(String referralCode);

    // ============================================================
    // UNIQUE VALIDATION METHODS
    // ============================================================

    boolean existsByEmailExcludingDriver(String email, String excludePid);

    boolean existsByMobileNumberExcludingDriver(String mobileNumber, String excludePid);

    boolean existsByReferralCodeExcludingDriver(String referralCode, String excludePid);

    // ============================================================
    // PROFILE & VERIFICATION
    // ============================================================

    Page<Driver> findRecentlyRegisteredDrivers(Instant registeredAfter, Pageable pageable);

    Page<Driver> findDriversByNamePattern(String namePattern, String accountStatus, Pageable pageable);

    Optional<Driver> findByMobileNumberFlexible(String mobileNumber, String countryCode);

    // ============================================================
    // REFERRAL SYSTEM
    // ============================================================

    List<Driver> findDriversByUsedReferralCode(String referralCode);

    Page<Driver> findDriversWithUnusedReferralCodes(Pageable pageable);

    Long countReferralsByCode(String referralCode);

    // ============================================================
    // ANALYTICS & REPORTING
    // ============================================================

    Long countDriversByAccountStatus(String accountStatus);

    Long countDriversByCountryCode(String countryCode);

    Map<String, Long> getTopCountriesByDriverCount(int limit);

    Page<Driver> findDriversByIds(List<String> driverIds, Pageable pageable);
}
