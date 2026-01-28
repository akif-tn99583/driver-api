package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.DriverSocialApp;
import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DriverSocialAppRepository extends JpaRepository<DriverSocialApp, Long> {

    // Query by socialId + providerName (case-insensitive)
    @Query("SELECT d FROM DriverSocialApp d " +
            "WHERE d.socialId = :socialId " +
            "AND LOWER(d.socialLoginAuthProvider.providerName) = LOWER(:providerName)")
    Optional<DriverSocialApp> findBySocialIdAndProviderNameIgnoreCase(
            @Param("socialId") String socialId,
            @Param("providerName") String providerName
    );

    // Query by providerName + driverId (case-insensitive)
    @Query("SELECT d FROM DriverSocialApp d " +
            "WHERE LOWER(d.socialLoginAuthProvider.providerName) = LOWER(:providerName) " +
            "AND d.driver.pid = :driverId")
    Optional<DriverSocialApp> findBySocialLoginAuthProviderProviderNameAndDriverIdIgnoreCase(
            @Param("providerName") String providerName,
            @Param("driverId") String driverId
    );

    boolean existsByDriverIdAndSocialLoginAuthProviderId(Long driverId, Long socialLoginAuthProviderId);

    Optional<DriverSocialApp> findByDriverIdAndSocialLoginAuthProviderId(Long driverId, Long socialLoginAuthProviderId);
}
