package com.technonext.ridesharing.driverservice.service;


import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverSocialAppDTO;
import com.technonext.ridesharing.driverservice.model.entity.Driver;
import com.technonext.ridesharing.driverservice.model.entity.DriverSocialApp;
import com.technonext.ridesharing.driverservice.model.entity.PendingRegistration;
import com.technonext.ridesharing.driverservice.model.entity.SocialLoginAuthProvider;

import java.util.Optional;

public interface DriverSocialAppService {
    Optional<DriverSocialApp> findBySocialIdAndSocialAuthProvider(String socialId, String providerName);

    Optional<DriverSocialApp> findBySocialAuthProviderAndDriverId(String providerName, String driverId);

    DriverSocialApp createNewDriverSocialApp(PendingRegistration pendingRegistration, Driver driver) throws DriverException;

    /**
     * Checks whether a driver is already linked to a specific social authentication provider.
     *
     * @param driverId                  ID of the driver
     * @param socialLoginAuthProviderId ID of the social login provider
     * @return true if the driver is linked, false otherwise
     */
    boolean existsByDriverIdAndSocialAuthProviderId(Long driverId, Long socialLoginAuthProviderId);

    /**
     * Creates a social login entry for a driver with the specified provider and UID.
     *
     * @param driver    The driver entity
     * @param provider  The social login provider
     * @param socialUid The UID from the social provider
     * @return DTO representing the newly created driver social app
     */
    DriverSocialAppDTO createDriverSocialApp(Driver driver, SocialLoginAuthProvider provider, String socialUid);

    /**
     * Retrieves a DriverSocialApp entity matching the given driver ID,
     * social login provider ID
     * Returns an Optional containing the entity if found, or empty if not.
     */
    Optional<DriverSocialApp> findByDriverIdAndSocialAuthProviderId(Long driverId, Long providerId);

    /**
     * Deletes the specified DriverSocialApp entity from the database.
     * Performs a permanent removal of the record.
     * No return value; the operation is void.
     */
    void deleteDriverSocialApp(DriverSocialApp driverSocialApp);
}
