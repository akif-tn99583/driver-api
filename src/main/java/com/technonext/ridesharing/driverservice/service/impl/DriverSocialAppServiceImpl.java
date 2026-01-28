package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.constant.statusdictionary.DriverStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverSocialAppDTO;
import com.technonext.ridesharing.driverservice.model.entity.Driver;
import com.technonext.ridesharing.driverservice.model.entity.DriverSocialApp;
import com.technonext.ridesharing.driverservice.model.entity.PendingRegistration;
import com.technonext.ridesharing.driverservice.model.entity.SocialLoginAuthProvider;
import com.technonext.ridesharing.driverservice.repository.DriverSocialAppRepository;
import com.technonext.ridesharing.driverservice.service.DriverSocialAppService;
import com.technonext.ridesharing.driverservice.service.SocialLoginAuthProviderService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Log4j2
@Service
@Transactional
@RequiredArgsConstructor
public class DriverSocialAppServiceImpl implements DriverSocialAppService {

    private final DriverSocialAppRepository driverSocialAppRepository;
    private final SocialLoginAuthProviderService socialLoginAuthProviderService;

    @Override
    public Optional<DriverSocialApp> findBySocialIdAndSocialAuthProvider(String socialId, String providerName) {
        return driverSocialAppRepository.findBySocialIdAndProviderNameIgnoreCase(socialId, providerName);
    }

    @Override
    public Optional<DriverSocialApp> findBySocialAuthProviderAndDriverId(String providerName, String driverId) {
        return driverSocialAppRepository.findBySocialLoginAuthProviderProviderNameAndDriverIdIgnoreCase(providerName, driverId);
    }

    @Override
    @Transactional
    public DriverSocialApp createNewDriverSocialApp(PendingRegistration pendingRegistration, Driver driver) throws DriverException {
        String socialId = pendingRegistration.getSocialId();
        String providerName = pendingRegistration.getSocialAuthProvider();

        log.debug("Attempting to create new DriverSocialApp for driverId: {}, socialId: {}, provider: {}",
                driver.getPid(), socialId, providerName);

        SocialLoginAuthProvider socialLoginAuthProvider = socialLoginAuthProviderService
                .findByProviderNameIgnoreCase(providerName)
                .orElseThrow(() -> new DriverException(
                        DriverStatusDictionary.SOCIAL_AUTH_PROVIDER_NOT_FOUND.getMessage(),
                        DriverStatusDictionary.SOCIAL_AUTH_PROVIDER_NOT_FOUND.getStatusCode()
                ));

        // Check uniqueness of socialId + provider
        if (driverSocialAppRepository.findBySocialIdAndProviderNameIgnoreCase(socialId, providerName).isPresent()) {
            log.warn("DriverSocialApp already exists with socialId: {} and provider: {}", socialId, providerName);
            throw new DriverException(
                    DriverStatusDictionary.SOCIAL_ID_ALREADY_EXISTS.getMessage(),
                    DriverStatusDictionary.SOCIAL_ID_ALREADY_EXISTS.getStatusCode()
            );
        }

        DriverSocialApp driverSocialApp = DriverSocialApp.builder()
                .driver(driver)
                .socialId(socialId)
                .socialLoginAuthProvider(socialLoginAuthProvider)
                .verifiedAt(pendingRegistration.getCreatedAt())
                .build();

        DriverSocialApp savedApp = driverSocialAppRepository.save(driverSocialApp);
        log.info("DriverSocialApp created successfully with ID: {}", savedApp.getId());

        return savedApp;
    }

    @Override
    public boolean existsByDriverIdAndSocialAuthProviderId(Long driverId, Long socialLoginAuthProviderId) {
        return driverSocialAppRepository.existsByDriverIdAndSocialLoginAuthProviderId(driverId, socialLoginAuthProviderId);
    }

    @Override
    public DriverSocialAppDTO createDriverSocialApp(Driver driver, SocialLoginAuthProvider provider, String socialUid) {
        DriverSocialApp driverSocialApp = DriverSocialApp.builder()
                .driver(driver)
                .socialId(socialUid)
                .socialLoginAuthProvider(provider)
                .verifiedAt(Instant.now())
                .build();

        DriverSocialApp savedDriverSocialApp = driverSocialAppRepository.save(driverSocialApp);
        log.info("DriverSocialApp created successfully with ID: {}", savedDriverSocialApp.getId());

        return toDriverSocialAppDto(savedDriverSocialApp);
    }

    /**
     * Maps a {@link DriverSocialApp} entity to {@link DriverSocialAppDTO}.
     *
     * @param driverSocialApp the entity to map
     * @return the corresponding DriverSocialAppDTO
     */
    public DriverSocialAppDTO toDriverSocialAppDto(DriverSocialApp driverSocialApp) {
        if (driverSocialApp == null) {
            return null;
        }

        return DriverSocialAppDTO.builder()
                .id(driverSocialApp.getId())
                .driverId(driverSocialApp.getDriver().getId())
                .socialId(driverSocialApp.getSocialId())
                .verifiedAt(driverSocialApp.getVerifiedAt())
                .socialAuthProviderName(driverSocialApp.getSocialLoginAuthProvider().getProviderName())
                .build();
    }


    @Override
    public Optional<DriverSocialApp> findByDriverIdAndSocialAuthProviderId(Long driverId, Long socialLoginAuthProviderId) {
        return driverSocialAppRepository.findByDriverIdAndSocialLoginAuthProviderId(driverId, socialLoginAuthProviderId);
    }

    @Override
    public void deleteDriverSocialApp(DriverSocialApp driverSocialApp) {
        driverSocialAppRepository.delete(driverSocialApp);

    }


}
