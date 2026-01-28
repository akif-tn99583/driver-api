package com.technonext.ridesharing.driverservice.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.technonext.filemanager.service.FileManagerService;
import com.technonext.ridesharing.driverservice.annotation.ValidMobileNumber;
import com.technonext.ridesharing.driverservice.config.properties.OtpProperties;
import com.technonext.ridesharing.driverservice.constant.AppConstants;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.DriverStatusDictionary;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.GlobalErrorStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.ConfigurationException;
import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.exception.OtpVerificationException;
import com.technonext.ridesharing.driverservice.model.dto.internal.DriverDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.OtpVerificationDTO;
import com.technonext.ridesharing.driverservice.model.dto.request.AccountDeletionRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.DriverListFilterRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.SocialAccountConnectOrDisconnectRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.*;
import com.technonext.ridesharing.driverservice.model.entity.*;
import com.technonext.ridesharing.driverservice.model.enums.*;
import com.technonext.ridesharing.driverservice.model.mapper.DriverMapper;
import com.technonext.ridesharing.driverservice.model.mapper.DriverRegistrationMapper;
import com.technonext.ridesharing.driverservice.repository.*;
import com.technonext.ridesharing.driverservice.repository.scylla.DriverLoginRecordRepository;
import com.technonext.ridesharing.driverservice.repository.specifications.DriverSpecification;
import com.technonext.ridesharing.driverservice.security.otp.OtpUtils;
import com.technonext.ridesharing.driverservice.security.util.HashingUtils;
import com.technonext.ridesharing.driverservice.security.util.SecurityUtils;
import com.technonext.ridesharing.driverservice.service.*;
import com.technonext.ridesharing.driverservice.util.MaskingUtils;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.*;

import static com.technonext.ridesharing.driverservice.constant.AppConstants.*;

@Service
@RequiredArgsConstructor
@Log4j2
@Transactional
public class DriverServiceImpl implements DriverService {

    private final DriverRepository driverRepository;

    private final DriverRegistrationRepository driverRegistrationRepository;
    private final DriverMapper driverMapper;
    private final FileManagerService fileManagerService;
    private final MaskingUtils maskingUtils;
    private final DriverRegistrationMapper driverRegistrationMapper;
    private final DriverLoginRecordRepository driverLoginRecordRepository;
    private final DriverIdentityRepository driverIdentityRepository;
    private final DriverLicenseRepository driverLicenseRepository;
    private final DriverAdditionalIdentityRepository driverAdditionalIdentityRepository;
    private final PreferredAddressService preferredAddressService;
    private final DriverStatusService driverStatusService;
    private final DriverPreferencesService driverPreferencesService;
    private final PendingFleetCreationRepository pendingFleetCreationRepository;
    private final DriverSocialAppService driverSocialAppService;
    private final SocialLoginAuthProviderService socialLoginAuthProviderService;
    private final SecurityUtils securityUtils;

    private final OtpUtils otpUtils;
    private final HashingUtils hashingUtils;
    private final OtpProperties otpProperties;

    @Value("${driver.deletion.grace-period-days:30}")
    private int deletionGracePeriodDays;

    private static final String ROLE_ADMIN = "ROLE_ADMIN";
    private static final String ROLE_DRIVER = "ROLE_DRIVER";

    /**
     * Finds a driver by their mobile number.
     *
     * @param mobileNumber the mobile number to search for (must be a valid mobile number)
     * @return the {@link DriverDTO} if found
     * @throws DriverException if no driver is found with the given mobile number
     */
    @Override
    public Optional<DriverDTO> findByMobileNumber(String mobileNumber) throws DriverException {
        String maskedMobile = maskingUtils.maskMobileNumber(mobileNumber);
        log.info("Searching for driver with mobile number: {}", maskedMobile);
        try {
            Optional<Driver> driverOpt = driverRepository.findByMobileNumber(mobileNumber);

            Optional<DriverDTO> result = driverOpt.map(driverMapper::toDriverDto);

            if (result.isPresent()) {
                log.debug("Driver found for mobile: {}", maskedMobile);
            } else {
                log.debug("No driver found for mobile: {}", maskedMobile);
            }

            return result;
        } catch (DataAccessException e) {
            throw new DriverException(
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getStatusCode()
            );
        } catch (Exception e) {
            throw new DriverException(
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getStatusCode()
            );
        }
    }

    /**
     * Finds a driver by their mobile number.
     *
     * @param mobileNumber the mobile number to search for (must be a valid mobile number)
     * @return the {@link DriverDTO} if found
     * @throws DriverException if no driver is found with the given mobile number
     */
    @Override
    public Optional<Driver> findDriverByMobileNumber(String mobileNumber) throws DriverException {
        String maskedMobile = maskingUtils.maskMobileNumber(mobileNumber);
        log.info("Searching for driver with mobile number: {}", maskedMobile);
        try {
            Optional<Driver> driverOpt = driverRepository.findByMobileNumber(mobileNumber);


            if (driverOpt.isPresent()) {
                log.debug("Driver found for mobile: {}", maskedMobile);
            } else {
                log.debug("No driver found for mobile: {}", maskedMobile);
            }

            return driverOpt;
        } catch (DataAccessException e) {
            throw new DriverException(
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getStatusCode()
            );
        } catch (Exception e) {
            throw new DriverException(
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getStatusCode()
            );
        }
    }

    /**
     * Finds a driver by their email.
     *
     * @param email the email to search for (must be a valid email)
     * @return the {@link DriverDTO} if found
     * @throws DriverException if no driver is found with the given mobile number
     */
    @Override
    public Optional<DriverDTO> findByEmail(String email) throws DriverException {
        String maskedEmail = maskingUtils.maskEmail(email);
        log.info("Searching for driver with mobile number: {}", maskedEmail);
        try {
            Optional<Driver> driverOpt = driverRepository.findByEmail(email);

            Optional<DriverDTO> result = driverOpt.map(driverMapper::toDriverDto);

            if (result.isPresent()) {
                log.debug("Driver found for email: {}", maskedEmail);
            } else {
                log.debug("No driver found for email: {}", maskedEmail);
            }

            return result;
        } catch (DataAccessException e) {
            throw new DriverException(
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getStatusCode()
            );
        } catch (Exception e) {
            throw new DriverException(
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getStatusCode()
            );
        }
    }

    /**
     * Creates a new driver using the provided mobile number if not already registered.
     *
     * @param mobileNumber the valid mobile number to associate with the new driver
     * @return the newly created {@link DriverDTO}
     * @throws DriverException if a driver already exists or creation fails
     */
    @Override
    public DriverDTO createDriverByMobileNumber(@NotNull @ValidMobileNumber String mobileNumber) throws DriverException {
        String maskedMobile = maskingUtils.maskMobileNumber(mobileNumber);
        log.debug("Attempting to create driver for mobile number: {}", maskedMobile);

        try {
            if (driverRepository.existsByMobileNumber(mobileNumber)) {
                log.warn("Driver already exists with mobile number: {}", maskedMobile);
                throw new DriverException(
                        DriverStatusDictionary.MOBILE_ALREADY_EXISTS.getMessage(),
                        DriverStatusDictionary.MOBILE_ALREADY_EXISTS.getStatusCode()
                );
            }

            Driver driver = Driver.builder()
                    .mobileNumber(mobileNumber)
                    .mobileVerifiedAt(Instant.now())
                    .build();

            Driver savedDriver = driverRepository.save(driver);
            log.info("Driver created with ID: {}", savedDriver.getPid());

            DriverAccountStatusResponse driverStatusById = getDriverStatusById(savedDriver.getPid());
            DriverDTO driverDto = driverMapper.toDriverDto(savedDriver);
            driverDto.setAccountStatus(driverStatusById.getAccountStatus());
            return driverDto;

        } catch (DataIntegrityViolationException | ConstraintViolationException e) {
            log.warn("Unique constraint violation while creating driver for mobile: {}", maskedMobile, e);
            throw new DriverException(
                    DriverStatusDictionary.MOBILE_ALREADY_EXISTS.getMessage(),
                    DriverStatusDictionary.MOBILE_ALREADY_EXISTS.getStatusCode()
            );
        } catch (DataAccessException e) {
            log.warn("Database access error while creating driver for mobile: {}", maskedMobile, e);
            throw new DriverException(
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getStatusCode()
            );
        } catch (Exception e) {
            log.warn("Unexpected error while creating driver for mobile: {}", maskedMobile, e);
            throw new DriverException(
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getStatusCode()
            );
        }
    }

    /**
     * Links the provided mobile number to the specified driver account.
     * Ensures the mobile number is not already associated with another driver.
     *
     * @param driverId     the unique mobile of the driver
     * @param mobileNumber the mobile number to be linked
     * @return {@link DriverDTO} representing the updated driver with the linked mobile number
     * @throws DriverException if the mobile number is already in use, the driver is not found,
     *                         or a database error occurs during the update
     */
    @Override
    public DriverDTO linkMobileNumber(String driverId, String mobileNumber) throws DriverException {
        String maskedMobile = maskingUtils.maskMobileNumber(mobileNumber);
        try {
            // Ensure mobile number isn't already linked to another driver
            if (driverRepository.existsByMobileNumber(mobileNumber)) {
                throw new DriverException(
                        DriverStatusDictionary.MOBILE_ALREADY_EXISTS.getMessage(),
                        DriverStatusDictionary.MOBILE_ALREADY_EXISTS.getStatusCode()
                );
            }

            Optional<Driver> driverOpt = driverRepository.findByPid(driverId);
            if (driverOpt.isEmpty()) {
                throw new DriverException(
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                );
            }

            Driver driver = driverOpt.get();
            driver.setMobileNumber(mobileNumber);

            Driver savedDriver = driverRepository.save(driver);

            log.info("Mobile number {} successfully linked to driver {}", maskedMobile, driverId);
            return driverMapper.toDriverDto(savedDriver);
        } catch (DataIntegrityViolationException | ConstraintViolationException e) {
            log.warn("Unique constraint violation while linking mobile number: {}", maskedMobile, e);
            throw new DriverException(
                    DriverStatusDictionary.MOBILE_ALREADY_EXISTS.getMessage(),
                    DriverStatusDictionary.MOBILE_ALREADY_EXISTS.getStatusCode()
            );
        } catch (DataAccessException e) {
            log.warn("Database access error while linking mobile number: {}", maskedMobile, e);
            throw new DriverException(
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getStatusCode()
            );
        } catch (Exception e) {
            log.warn("Unexpected error while linking mobile number: {}", maskedMobile, e);
            throw new DriverException(
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getStatusCode()
            );
        }
    }

    /**
     * Retrieves the profile of a driver by their unique driver ID.
     *
     * @param driverId the ID of the driver
     * @return a {@link DriverProfileResponse} containing basic profile information, or {@code null} if not found
     */
    @Override
    public DriverResponse getDriverProfileById(String driverId) throws DriverException {
        try {
            Driver driver = driverRepository.findByPid(driverId)
                    .orElseThrow(() -> new DriverException(
                            DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                            DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                    ));

            driver.setFullName(driver.getFullName() != null ? driver.getFullName() : "");
            String profilePictureUrl = getProfilePictureUrl(driver.getProfilePicturePath());
            return driverMapper.toResponse(driver, profilePictureUrl);

        } catch (IOException e) {
            throw new DriverException(
                    DriverStatusDictionary.FILE_NOT_FOUND.getMessage(),
                    DriverStatusDictionary.FILE_NOT_FOUND.getStatusCode()
            );
        }
    }


    private boolean hasRole(String[] roles, String role) {
        if (roles == null) return false;
        for (String r : roles) {
            if (role.equals(r)) return true;
        }
        return false;
    }

    private void addDriverFields(DriverDetailResponse.DriverDetailResponseBuilder builder, Driver driver) {
        builder.countryCode(driver.getCountryCode())
                .cityCode(driver.getCityCode())
                .cityName(driver.getCityName())
                .serviceTypeCode(driver.getServiceTypeCode())
                .serviceTypeName(driver.getServiceTypeName())
                .licenseRequired(driver.getLicenseRequired())
                .referralCode(driver.getReferralCode())
                .usedReferralCode(driver.getUsedReferralCode())
                .suspensionStatus(driver.getSuspensionStatus())
                .subscriptionStatus(driver.getSubscriptionStatus())
                .totalRide("0"); // Initially set to 0, will be implemented in future
    }

    private void addAdminFields(DriverDetailResponse.DriverDetailResponseBuilder builder, String[] roles) {
        builder.roles(roles);
    }

    @Override
    public DriverDetailResponse getDriverDetailsById(String driverId, String[] requestingUserRoles) throws DriverException, IOException {
        Driver driver = driverRepository.findByPid(driverId)
                .orElseThrow(() -> new DriverException(
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                ));

        DriverAccountStatusResponse accountStatusDetails = getDriverStatusById(driverId);

        // Get preferred destinations
        PreferredAddressResponse preferredDestinations = null;
        try {
            preferredDestinations = preferredAddressService.getDriverPreferredAddress(driverId);
        } catch (Exception e) {
            log.warn("Could not fetch preferred destinations for driver {}: {}", driverId, e.getMessage());
        }

        // Get assigned vehicle details from external API
        AssignedVehicleResponse assignedVehicle = null;

        try {
            assignedVehicle = driverStatusService.getDriverStatusDetails(driverId);
        } catch (Exception e) {
            log.warn("Could not fetch assigned vehicle details for driver {}: {}", driverId, e.getMessage());
        }
        // Always set public/basic fields
        DriverDetailResponse.DriverDetailResponseBuilder builder = DriverDetailResponse.builder()
                .driverId(driver.getPid())
                .name(driver.getFullName())
                .mobileNumber(driver.getMobileNumber())
                .email(driver.getEmail())
                .profilePictureUrl(getProfilePictureUrl(driver.getProfilePicturePath()))
                .profilePictureVersion(driver.getProfilePictureVersion())
                .accountStatus(driver.getAccountStatus())
                .availabilityStatus(driver.getAvailabilityStatus())
                .registrationStatus(driver.getRegistrationStatus())
                .rating(driver.getRating())
                .preferredDestinations(preferredDestinations)
                .assignedVehicle(assignedVehicle)
                .accountStatusDetails(accountStatusDetails);

        boolean isAdmin = hasRole(requestingUserRoles, ROLE_ADMIN);
        boolean isDriver = hasRole(requestingUserRoles, ROLE_DRIVER);

        // Extended information (visible to ADMIN and DRIVER roles)
        if (isAdmin || isDriver) {
            addDriverFields(builder, driver);
        }

        // Admin-only information (visible only to ADMIN role)
        if (isAdmin) {
            addAdminFields(builder, requestingUserRoles);
        }

        return builder.build();
    }

    /**
     * Private method to get driver details with optional assigned vehicle information
     */
    private DriverDetailResponse getDriverDetailsByIdWithOptionalVehicle(String driverId, String[] requestingUserRoles, boolean includeAssignedVehicle, boolean includePreference) throws DriverException, IOException {
        Driver driver = driverRepository.findByPid(driverId)
                .orElseThrow(() -> new DriverException(
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                ));

        DriverAccountStatusResponse accountStatusDetails = getDriverStatusById(driverId);

        // Get preferred destinations
        PreferredAddressResponse preferredDestinations = null;
        try {
            preferredDestinations = preferredAddressService.getDriverPreferredAddress(driverId);
        } catch (Exception e) {
            log.warn("Could not fetch preferred destinations for driver {}: {}", driverId, e.getMessage());
        }

        // Get assigned vehicle details from external API only if requested
        AssignedVehicleResponse assignedVehicle = null;
        if (includeAssignedVehicle) {
            try {
                assignedVehicle = driverStatusService.getDriverStatusDetails(driverId);
            } catch (Exception e) {
                log.warn("Could not fetch assigned vehicle details for driver {}: {}", driverId, e.getMessage());
            }
        }

        // Get driver preferences if requested and assigned vehicle exists
        Object preferences = null;
        if (includePreference && assignedVehicle != null && assignedVehicle.getServiceType() != null) {
            try {
                DriverPreferencesResponse fullPreferences = driverPreferencesService.getPreferencesByServiceType(assignedVehicle.getServiceType());
                // Filter preferences to only show selected ones with name only (for driver details endpoint)
                preferences = filterPreferencesForDriverDetails(fullPreferences);
            } catch (Exception e) {
                log.warn("Could not fetch driver preferences for driver {} with service type {}: {}", 
                        driverId, assignedVehicle.getServiceType(), e.getMessage());
            }
        }

        // Always set public/basic fields
        DriverDetailResponse.DriverDetailResponseBuilder builder = DriverDetailResponse.builder()
                .driverId(driver.getPid())
                .name(driver.getFullName())
                .mobileNumber(driver.getMobileNumber())
                .email(driver.getEmail())
                .profilePictureUrl(getProfilePictureUrl(driver.getProfilePicturePath()))
                .profilePictureVersion(driver.getProfilePictureVersion())
                .accountStatus(driver.getAccountStatus())
                .availabilityStatus(driver.getAvailabilityStatus())
                .registrationStatus(driver.getRegistrationStatus())
                .rating(driver.getRating())
                .preferredDestinations(preferredDestinations)
                .assignedVehicle(assignedVehicle)
                .accountStatusDetails(accountStatusDetails)
                .preferences(preferences);

        boolean isAdmin = hasRole(requestingUserRoles, ROLE_ADMIN);
        boolean isDriver = hasRole(requestingUserRoles, ROLE_DRIVER);

        // Extended information (visible to ADMIN and DRIVER roles)
        if (isAdmin || isDriver) {
            addDriverFields(builder, driver);
        }

        // Admin-only information (visible only to ADMIN role)
        if (isAdmin) {
            addAdminFields(builder, requestingUserRoles);
        }

        return builder.build();
    }

    /**
     * Filters preferences response for driver details endpoint:
     * - Only includes preferences where selected is true
     * - Returns filtered response with only category and preference name fields
     */
    private DriverPreferencesFilteredResponse filterPreferencesForDriverDetails(DriverPreferencesResponse fullPreferences) {
        if (fullPreferences == null || fullPreferences.getServices() == null) {
            return null;
        }

        List<DriverPreferencesFilteredResponse.ServiceCategoryDto> filteredServices = fullPreferences.getServices().stream()
                .map(service -> {
                    // Filter preferences to only include selected ones with name only
                    List<DriverPreferencesFilteredResponse.PreferenceDto> filteredPreferences = service.getPreferences() != null ?
                            service.getPreferences().stream()
                                    .filter(DriverPreferencesResponse.PreferenceDto::isSelected)
                                    .map(pref -> DriverPreferencesFilteredResponse.PreferenceDto.builder()
                                            .name(pref.getName())
                                            .build())
                                    .toList() : null;

                    return DriverPreferencesFilteredResponse.ServiceCategoryDto.builder()
                            .category(service.getCategory())
                            .preferences(filteredPreferences)
                            .build();
                })
                .filter(service -> service.getPreferences() != null && !service.getPreferences().isEmpty())
                .toList();

        return DriverPreferencesFilteredResponse.builder()
                .services(filteredServices)
                .build();
    }

    @Override
    public List<DriverDetailResponse> getDriverDetailsList(List<String> driverIds, String[] requestingUserRoles) throws DriverException {
        List<DriverDetailResponse> driverDetailsList = new ArrayList<>();

        for (String driverId : driverIds) {
            try {
                DriverDetailResponse driverDetail = getDriverDetailsById(driverId, requestingUserRoles);
                driverDetailsList.add(driverDetail);
            } catch (DriverException | IOException e) {
                log.warn("Failed to get details for driver {}: {}", driverId, e.getMessage());
            }
        }

        if (driverDetailsList.isEmpty()) {
            throw new DriverException(
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
            );
        }

        return driverDetailsList;
    }

    @Override
    public PaginatedResponse<DriverDetailResponse> getDriverDetailsListPaginated(
            List<String> driverIds,
            String[] requestingUserRoles,
            int page,
            int size,
            boolean includeAssignedVehicle,
            boolean includePreference) throws DriverException {

        // Create Pageable for database-level pagination
        Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size);

        log.info("Searching for drivers with IDs: {}, page: {}, size: {}, includeAssignedVehicle: {}, includePreference: {}",
                driverIds, page, size, includeAssignedVehicle, includePreference);

        // Get paginated drivers from database
        Page<Driver> driverPage = driverRepository.findDriversByIds(driverIds, pageable);

        // Convert drivers to DriverDetailResponse with conditional assigned vehicle and preferences
        List<DriverDetailResponse> driverDetails = new ArrayList<>();
        for (Driver driver : driverPage.getContent()) {
            try {
                DriverDetailResponse driverDetail = getDriverDetailsByIdWithOptionalVehicle(driver.getPid(), requestingUserRoles, includeAssignedVehicle, includePreference);
                driverDetails.add(driverDetail);
            } catch (DriverException | IOException e) {
                log.warn("Failed to get details for driver {}: {}", driver.getPid(), e.getMessage());
                // Continue with other drivers even if one fails
            }
        }

        // If no drivers were found in database, return empty paginated response
        if (driverPage.isEmpty()) {
            log.warn("No drivers found for the provided IDs: {}", driverIds);
            Pagination pagination = Pagination.builder()
                    .pageNumber(page)
                    .pageSize(size)
                    .totalElements(0L)
                    .totalPages(0)
                    .first(true)
                    .last(true)
                    .build();

            return PaginatedResponse.<DriverDetailResponse>builder()
                    .content(new ArrayList<>())
                    .pagination(pagination)
                    .build();
        }

        // If no drivers were successfully processed but database had results, throw exception
        if (driverDetails.isEmpty() && !driverPage.isEmpty()) {
            throw new DriverException(
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
            );
        }

        // Create pagination info from Spring Data Page
        Pagination pagination = Pagination.builder()
                .pageNumber(driverPage.getNumber())
                .pageSize(driverPage.getSize())
                .totalElements(driverPage.getTotalElements())
                .totalPages(driverPage.getTotalPages())
                .first(driverPage.isFirst())
                .last(driverPage.isLast())
                .build();

        return PaginatedResponse.<DriverDetailResponse>builder()
                .content(driverDetails)
                .pagination(pagination)
                .build();
    }

    /**
     * Checks whether a driver exists with the specified driver ID.
     *
     * @param driverId the driver ID to check
     * @return {@code true} if a driver exists, {@code false} otherwise
     */
    @Override
    public boolean existsByDriverId(String driverId) {
        return driverRepository.existsByPid(driverId);
    }

    /**
     * Retrieves a driver's data by their driver ID.
     *
     * @param driverId the unique driver ID
     * @return the {@link DriverDTO} if found, otherwise {@code Optional.empty()}
     * @throws DriverException if database or internal error occurs
     */
    @Override
    public Optional<DriverDTO> findByDriverId(@NotNull String driverId) throws DriverException {
        try {
            log.debug("Driver for driverId: {}", driverId);
            Optional<Driver> driverOpt = driverRepository.findByPid(driverId);

            Optional<DriverDTO> result = driverOpt.map(driverMapper::toDriverDto);

            if (result.isPresent()) {
                log.debug("Driver found for driverId: {}", driverId);
            } else {
                log.debug("No driver found for driverId: {}", driverId);
            }

            return result;
        } catch (DataAccessException e) {
            log.warn("Database error while finding driver by driverId: {}", driverId, e);
            throw new DriverException(
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getStatusCode()
            );
        } catch (Exception e) {
            log.warn("Unexpected error while finding driver by driverId: {}", driverId, e);
            throw new DriverException(
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getStatusCode()
            );
        }
    }

    /**
     * Updates an existing driver's details.
     *
     * @param driverDTO the updated driver data
     * @return the updated {@link DriverDTO}
     * @throws DriverException if the driver with the given ID does not exist
     */
    @Override
    public DriverDTO update(@Valid DriverDTO driverDTO) throws DriverException {
        Driver driverEntity;

        Optional<Driver> existingDriver = driverRepository.findByPid(driverDTO.getDriverId());
        if (existingDriver.isPresent()) {
            driverEntity = existingDriver.get();
            driverEntity = driverMapper.updateDriverFromDTO(driverDTO, driverEntity);
            // Save the updated entity to trigger AOP aspect
            driverEntity = driverRepository.save(driverEntity);
        } else {
            throw new DriverException(
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
            );
        }

        return driverMapper.toDriverDto(driverEntity);
    }

    @Override
    public DriverProfileResponse getDriverProfileById() throws DriverException {
        String driverId = securityUtils.getCurrentDriverId();

        try {
            // Step 1: Fetch driver or throw exception
            DriverDTO driver = findByDriverId(driverId)
                    .orElseThrow(() -> new DriverException(
                            DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                            DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                    ));

            // Step 2: Fetch all related entities in parallel (if using async repositories)
            // Or fetch them sequentially - all are independent queries
            DriverIdentity latestDriverIdentity = driverIdentityRepository
                    .findTopByDriverIdOrderByCreatedAtDesc(driverId)
                    .orElse(null);

            DriverLicense latestDrivingLicense = driverLicenseRepository
                    .findTopByDriverIdOrderByCreatedAtDesc(driverId)
                    .orElse(null);

            DriverSocialApp facebookAccount = driverSocialAppService
                    .findBySocialAuthProviderAndDriverId(AppConstants.FIREBASE_TOKEN_AUTH_PROVIDER_FACEBOOK, driverId)
                    .orElse(null);

            DriverSocialApp googleAccount = driverSocialAppService
                    .findBySocialAuthProviderAndDriverId(AppConstants.FIREBASE_TOKEN_AUTH_PROVIDER_GOOGLE, driverId)
                    .orElse(null);

            DriverAdditionalIdentity latestDriverAdditionalIdentity = driverAdditionalIdentityRepository
                    .findTopByDriverIdOrderByCreatedAtDesc(driverId)
                    .orElse(null);

            // Step 3: Build response using extracted methods
            return buildDriverProfileResponse(driver, latestDriverIdentity, latestDrivingLicense,
                    facebookAccount, googleAccount, latestDriverAdditionalIdentity);

        } catch (Exception e) {
            throw new DriverException(e.getMessage(), DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode(), e.getCause());
        }
    }

    /**
     * Builds the complete driver profile response from fetched entities.
     */
    private DriverProfileResponse buildDriverProfileResponse(
            DriverDTO driver,
            DriverIdentity driverIdentity,
            DriverLicense driverLicense,
            DriverSocialApp facebookAccount,
            DriverSocialApp googleAccount,
            DriverAdditionalIdentity additionalIdentity) throws IOException {

        return DriverProfileResponse.builder()
                .driverId(driver.getDriverId())
                .fullName(driver.getName())
                .mobileNumber(driver.getMobileNumber())
                .mobileNumberVerified(Objects.nonNull(driver.getMobileNumber()))
                .email(driver.getEmail())
                .emailVerified(Objects.nonNull(googleAccount))
                .accountStatus(Optional.ofNullable(driver.getAccountStatus())
                        .map(Enum::name)
                        .orElse(null))
                .profilePictureUrl(getProfilePictureUrl(driver.getProfilePicturePath()))
                .profilePictureVersion(driver.getProfilePictureVersion())
                .rating(driver.getRating())
                .googleAccountLinked(Objects.nonNull(googleAccount))
                .facebookAccountLinked(Objects.nonNull(facebookAccount))
                // Use mapper methods instead of manual mapping
                .driverIdentity(driverMapper.toIdentityDTO(driverIdentity))
                .driverAdditionalIdentity(driverMapper.toAdditionalIdentityDTO(additionalIdentity))
                .driverLicense(driverMapper.toLicenseDTO(driverLicense))
                .build();
    }

    /**
     * @return InputStream returns profile image of driver
     * @throws DriverException exceptions thrown when gets error
     */
    @Override
    public InputStream getProfileImage() throws DriverException {

        String driverId = securityUtils.getCurrentDriverId();
        try {
            Optional<DriverDTO> driver = findByDriverId(driverId);
            if (driver.isEmpty()) {
                throw new DriverException(
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                );
            }

            String profilePicturePath = driver.get().getProfilePicturePath();
            if (profilePicturePath == null || profilePicturePath.isEmpty()) {
                return null;
            }
            // File Manager Service Call
            return fileManagerService.downloadFile(profilePicturePath);

        } catch (DriverException e) {
            throw e; // Re-throw as-is
        } catch (Exception e) {
            throw new DriverException(e.getMessage(), DriverStatusDictionary.FILE_NOT_FOUND.getStatusCode(), e.getCause());
        }
    }

    /**
     * Retrieves the account status and profile information of the currently authenticated driver.
     * <p>
     * This method extracts the driver's unique identifier from the security context and delegates
     * the status resolution logic to {@link #getDriverStatusById(String)}.
     * </p>
     *
     * @return a {@link DriverAccountStatusResponse} containing the authenticated driver's
     * current account status and related profile details
     * @throws DriverException if the driver cannot be found or their status cannot be resolved
     */
    @Override
    public DriverAccountStatusResponse getCurrentDriverStatus() throws DriverException {
        String driverId = SecurityContextHolder.getContext().getAuthentication().getName();
        return getDriverStatusById(driverId);
    }

    /**
     * Retrieves the current account status and profile details of a driver by their unique ID.
     * <p>
     * This method determines the driver's account status based on their registration progress,
     * document verification status, and overall registration verification result. It returns a
     * {@link DriverAccountStatusResponse} object containing relevant profile and registration data.
     * </p>
     *
     * @param driverId the unique public identifier (PID) of the driver
     * @return a {@link DriverAccountStatusResponse} containing the driver's account status,
     * registration progress, and profile details
     * @throws DriverException if the driver cannot be found in the system
     */
    @Override
    public DriverAccountStatusResponse getDriverStatusById(String driverId) throws DriverException {
        Driver driver = driverRepository.findByPid(driverId)
                .orElseThrow(() -> new DriverException(
                                DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                                DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                        )
                );

        Optional<DriverRegistration> optionalDriverRegistration = driverRegistrationRepository.findByDriverId(driverId);

        // If deletion requested, return this state immediately (highest priority)
        if (AccountStatus.REQUESTED_FOR_DELETION.equals(driver.getAccountStatus())) {
            return buildDriverStatus(DriverAccountStatus.REQUESTED_FOR_DELETION, driver, optionalDriverRegistration.orElse(null));
        }

        if (optionalDriverRegistration.isEmpty()) {
            return buildDriverStatus(DriverAccountStatus.REGISTRATION_PENDING, driver, null);
        }

        DriverRegistration driverRegistration = optionalDriverRegistration.get();

        if (driverRegistration.getCompletedAt() == null) {
            return buildDriverStatus(DriverAccountStatus.REGISTRATION_IN_PROGRESS, driver, driverRegistration);
        }

        boolean allVerified = getDocumentsStatusForAccount(driver.getServiceTypeName().toLowerCase(), driverId);

        if (allVerified) {
            // Check the final verification
            return driver.getRegistrationStatus() == RegistrationStatus.VERIFIED
                    ? buildDriverStatus(DriverAccountStatus.REGISTRATION_COMPLETED, driver, driverRegistration)
                    : buildDriverStatus(DriverAccountStatus.VERIFICATION_IN_PROGRESS, driver, driverRegistration);
        }

        return buildDriverStatus(DriverAccountStatus.VERIFICATION_IN_PROGRESS, driver, driverRegistration);
    }

    private boolean getDocumentsStatusForAccount(String serviceTypeName, String driverId) {
        ServiceType serviceType = ServiceType.fromName(serviceTypeName);
        // Identity (always required)
        boolean identityVerified = driverIdentityRepository.findFirstByDriverIdOrderByVersionDesc(driverId)
                .map(identity -> identity.getVerificationStatus() == VerificationStatus.VERIFIED)
                .orElse(false);

        if (!identityVerified) {
            return false;
        }

        // License (only if required)
        boolean licenseVerified = serviceType.requiresLicense()
                ? driverLicenseRepository.findFirstByDriverIdOrderByVersionDesc(driverId)
                .map(license -> license.getVerificationStatus() == VerificationStatus.VERIFIED)
                .orElse(false)
                : true;

        // Additional Identity (only if present)
        boolean additionalIdentityVerified = driverAdditionalIdentityRepository
                .findFirstByDriverIdOrderByVersionDesc(driverId)
                .map(additional -> additional.getVerificationStatus() == VerificationStatus.VERIFIED)
                .orElse(true);

        return licenseVerified && additionalIdentityVerified;
    }

    /**
     * Builds a {@link DriverAccountStatusResponse} object that represents the current
     * account status and profile information of a driver.
     * <p>
     * This method constructs a response object based on the given {@link DriverAccountStatus},
     * {@link Driver}, and optionally the {@link DriverRegistration} data if the driver’s
     * registration process is still in progress.
     * </p>
     *
     * @param driverAccountStatus the current status of the driver's account (e.g. ACTIVE, SUSPENDED, REGISTRATION_IN_PROGRESS)
     * @param driver              the {@link Driver} entity containing profile and metadata information
     * @param driverRegistration  the {@link DriverRegistration} entity, used only if registration is still in progress
     * @return a fully populated {@link DriverAccountStatusResponse} containing the driver’s account status,
     * profile information, and registration details (if applicable)
     */
    private DriverAccountStatusResponse buildDriverStatus(DriverAccountStatus driverAccountStatus, Driver driver, DriverRegistration driverRegistration) {
        DriverAccountStatusResponse driverAccountStatusResponse = new DriverAccountStatusResponse();
        driverAccountStatusResponse.setAccountStatus(driverAccountStatus);

        if (driverAccountStatus == DriverAccountStatus.REGISTRATION_IN_PROGRESS) {
            driverAccountStatusResponse.setRegistrationDTO(driverRegistrationMapper.toDriverRegistrationDTO(driverRegistration));
        } else {
            driverAccountStatusResponse.setRegistrationDTO(null);
        }
        String profilePictureUrl = null;
        try {
            profilePictureUrl = getProfilePictureUrl(driver.getProfilePicturePath());
        } catch (IOException ioException) {
            log.warn("Failed to generate image link {}", ioException.getMessage());
        }

        driverAccountStatusResponse.setDriverId(driver.getPid());
        driverAccountStatusResponse.setFullName(driver.getFullName());
        driverAccountStatusResponse.setProfilePictureUrl(profilePictureUrl);
        driverAccountStatusResponse.setProfilePictureVersion(driver.getProfilePictureVersion());
        driverAccountStatusResponse.setRating(driver.getRating());
        driverAccountStatusResponse.setCityCode(driver.getCityCode());
        driverAccountStatusResponse.setCityName(driver.getCityName());
        driverAccountStatusResponse.setServiceTypeCode(driver.getServiceTypeCode());
        driverAccountStatusResponse.setServiceTypeName(driver.getServiceTypeName());

        return driverAccountStatusResponse;
    }

    public RegistrationStatus determineRegistrationStatusFromSteps(Set<RegistrationStep> registrationSteps) {
        if (registrationSteps == null || registrationSteps.isEmpty()) {
            return RegistrationStatus.NOT_STARTED;
        }

        long totalSteps = registrationSteps.size();
        long completedSteps = registrationSteps.stream().filter(RegistrationStep::isCompleted).count();

        if (completedSteps == 0) {
            return RegistrationStatus.NOT_VERIFIED;
        } else if (completedSteps == totalSteps) {
            return RegistrationStatus.VERIFIED;
        } else {
            return RegistrationStatus.IN_PROGRESS;
        }
    }

    /**
     * Updates the registration status of a driver by their driver ID.
     * Throws specific exceptions for missing driver or database errors.
     *
     * @param driverId the unique mobile of the driver
     * @param status   the new registration status to set
     * @throws DriverException if no driver is found with the given ID
     */
    public void updateRegistrationStatus(String driverId, RegistrationStatus status) throws DriverException {
        try {
            Optional<Driver> driverOpt = driverRepository.findByPid(driverId);
            if (driverOpt.isEmpty()) {
                throw new DriverException(
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                );
            }

            Driver driver = driverOpt.get();
            driver.setRegistrationStatus(status);
            driverRepository.save(driver);

        } catch (DataAccessException e) {
            throw new DriverException(
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getStatusCode()
            );
        } catch (Exception e) {
            throw new DriverException(
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getStatusCode()
            );
        }
    }

    @Override
    public void deleteMobileNumberForDriver(String driverId) {
        Optional<Driver> optionalDriver = driverRepository.findByPid(driverId);
        if (optionalDriver.isPresent()) {
            Driver driver = optionalDriver.get();
            driver.setMobileNumber(null);
            driverRepository.save(driver);
        }
    }

    /**
     * Save a login event record asynchronously.
     *
     * @param loginRecord the UserLoginRecord entity to save
     */
    @Async("taskExecutor")
    @Override
    public void saveLoginRecordAsync(DriverLoginRecord loginRecord) {
        try {
            driverLoginRecordRepository.save(loginRecord);
        } catch (DataAccessException e) {
            log.warn("Failed to save UserLoginRecord asynchronously: {}", loginRecord, e);
        }
    }

    @Override
    public Driver findById(Long driverId) throws DriverException {
        log.info("Searching for Driver with id: {}", driverId);
        try {
            Optional<Driver> driverOpt = driverRepository.findById(driverId);

            if (driverOpt.isPresent()) {
                log.debug("Driver found with id: {}", driverId);
                return driverOpt.get();
            } else {
                log.debug("No Driver found with id: {}", driverId);
                return null;  // Or throw exception if you prefer
            }

        } catch (DataAccessException e) {
            throw new DriverException(
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getStatusCode()
            );
        } catch (Exception e) {
            throw new DriverException(
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getStatusCode()
            );
        }
    }

    @Override
    @Transactional
    public Driver updateDriverByConfirmedLinked(Driver driver, PendingRegistration pendingRegistration) throws DriverException {
        String maskedMobile = maskingUtils.maskMobileNumber(driver.getMobileNumber());
        String email = pendingRegistration.getEmail();

        log.debug("Attempting to update driver ID: {} with mobile: {}, email: {}", driver.getPid(), maskedMobile, email);


        // Check email uniqueness (exclude current driver)
        if (driverRepository.existsByEmail(email)) {
            log.warn("Another driver already exists with email: {}", email);
            throw new DriverException(
                    DriverStatusDictionary.EMAIL_ALREADY_EXISTS.getMessage(),
                    DriverStatusDictionary.EMAIL_ALREADY_EXISTS.getStatusCode()
            );
        }

        // Perform update
        driver.setEmail(email);
        driver.setMobileVerifiedAt(Instant.now());
        driver.setEmailVerifiedAt(pendingRegistration.getCreatedAt());

        Driver updatedDriver = driverRepository.save(driver);
        log.info("Driver updated successfully with ID: {}", updatedDriver.getPid());

        return updatedDriver;
    }

    @Override
    public Driver createNewDriver(String mobileNumber, PendingRegistration pendingRegistration) throws DriverException {
        String maskedMobile = maskingUtils.maskMobileNumber(mobileNumber);
        String email = pendingRegistration.getEmail();

        log.debug("Attempting to create new driver with mobile: {}, email: {}", maskedMobile, email);
        // Check unique mobile
        if (driverRepository.existsByMobileNumber(mobileNumber)) {
            log.warn("Driver already exists with mobile number: {}", maskedMobile);
            throw new DriverException(
                    DriverStatusDictionary.MOBILE_ALREADY_EXISTS.getMessage(),
                    DriverStatusDictionary.MOBILE_ALREADY_EXISTS.getStatusCode()
            );
        }

        // Check unique email
        if (driverRepository.existsByEmail(email)) {
            log.warn("Driver already exists with email: {}", email);
            throw new DriverException(
                    DriverStatusDictionary.EMAIL_ALREADY_EXISTS.getMessage(),
                    DriverStatusDictionary.EMAIL_ALREADY_EXISTS.getStatusCode()
            );
        }

        // Build and save a new driver
        Driver driver = Driver.builder()
                .mobileNumber(mobileNumber)
                .email(email)
                .mobileVerifiedAt(Instant.now())
                .emailVerifiedAt(pendingRegistration.getCreatedAt())
                .build();

        Driver savedDriver = driverRepository.save(driver);
        log.info("Driver created successfully with ID: {}", savedDriver.getPid());

        return savedDriver;
    }

    @Override
    public Driver createDriverByMobile(String mobileNumber) throws DriverException {
        String maskedMobile = maskingUtils.maskMobileNumber(mobileNumber);
        log.debug("Attempting to create driver for mobile number: {}", maskedMobile);

        if (driverRepository.existsByMobileNumber(mobileNumber)) {
            log.warn("Driver already exists with mobile number: {}", maskedMobile);
            throw new DriverException(
                    DriverStatusDictionary.MOBILE_ALREADY_EXISTS.getMessage(),
                    DriverStatusDictionary.MOBILE_ALREADY_EXISTS.getStatusCode()
            );
        }

        Driver driver = Driver.builder()
                .mobileNumber(mobileNumber)
                .mobileVerifiedAt(Instant.now())
                .build();

        Driver savedDriver = driverRepository.save(driver);
        log.info("Driver created with ID: {}", savedDriver.getPid());
        return savedDriver;
    }

    @Override
    public PaginatedResponse<DriverListResponse> getDriverPaginatedList(int page, int size) throws DriverException {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
            Page<Driver> driverPage = driverRepository.findAll(pageable);

            // Map Driver entities -> DriverListResponse DTOs
            List<DriverListResponse> driverResponses = driverPage.getContent().stream()
                    .map(driver -> DriverListResponse.builder()
                            .pid(driver.getPid())
                            .mobileNumber(driver.getMobileNumber())
                            .email(driver.getEmail())
                            .name(driver.getFullName())
                            .accountStatus(driver.getAccountStatus())
                            .registrationStatus(driver.getRegistrationStatus())
                            .build()
                    )
                    .toList();

            // Wrap into PaginatedResponse
            return PaginatedResponse.from(new PageImpl<>(driverResponses, pageable, driverPage.getTotalElements()));

        } catch (Exception e) {
            log.error("Error fetching paginated drivers list: {}", e.getMessage(), e);
            throw new DriverException("Failed to fetch drivers list", e.getMessage());
        }
    }

    @Override
    public PaginatedResponse<DriverListResponse> getDriverPaginatedList(DriverListFilterRequest filterDriver, Pageable pageable) {

        Specification<Driver> spec = DriverSpecification.withFilters(filterDriver);

        Page<Driver> driverPage = driverRepository.findAll(spec, pageable);

        List<DriverListResponse> driverResponses = driverPage.getContent().stream()
                .map(driver -> DriverListResponse.builder()
                        .pid(driver.getPid())
                        .mobileNumber(driver.getMobileNumber())
                        .email(driver.getEmail())
                        .name(driver.getFullName())
                        .accountStatus(driver.getAccountStatus())
                        .registrationStatus(driver.getRegistrationStatus())
                        .build()
                )
                .toList();

        return PaginatedResponse.from(new PageImpl<>(driverResponses, pageable, driverPage.getTotalElements()));
    }

    @Override
    public void createPendingFleetCreation(String driverId, String mobileNumber, String reason) {
        PendingFleetCreation pendingFleetCreation = PendingFleetCreation.builder()
                .driverId(driverId)
                .mobileNumber(mobileNumber)
                .failureReason(reason)
                .build();

        pendingFleetCreationRepository.save(pendingFleetCreation);
    }

    @Override
    public DriverSocialAppDTO connectSocialAccount(@Valid SocialAccountConnectOrDisconnectRequest request) throws DriverException {
        try {
            // Step 1: Verify and decode Firebase ID token
            FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(request.getIdToken());
            log.debug("Decoded Firebase token for UID: {}", decodedToken.getUid());

            // Step 2: Extract and sign-in provider from Firebase claims
            String signInAuthProvider = signInProviderFromFirebaseToken(decodedToken);
            log.debug("Extract sign-in provider from firebase token: {}", signInAuthProvider);

            // Step 3: Ensure that Firebase sign-in provider matches requested provider
            if (!request.getSocialAuthProvider().getProviderName().equalsIgnoreCase(signInAuthProvider)) {
                throw new DriverException(
                        DriverStatusDictionary.SOCIAL_AUTH_PROVIDER_MISMATCH.getMessage(),
                        DriverStatusDictionary.SOCIAL_AUTH_PROVIDER_MISMATCH.getStatusCode()
                );
            }

            // Step 4: Retrieve and validate provider entity from database
            SocialLoginAuthProvider provider = socialLoginAuthProviderService
                    .findByProviderNameIgnoreCase(request.getSocialAuthProvider().getProviderName())
                    .orElseThrow(() -> new DriverException(
                            DriverStatusDictionary.SOCIAL_AUTH_PROVIDER_NOT_FOUND.getMessage(),
                            DriverStatusDictionary.SOCIAL_AUTH_PROVIDER_NOT_FOUND.getStatusCode()
                    ));

            // Step 5: Extract unique provider UID from Firebase identities
            String socialUid = extractIdentityValue(decodedToken, request.getSocialAuthProvider().getProviderName());
            log.debug("Extracted UID for provider {}: {}", provider.getProviderName(), socialUid);

            // Step 6: Retrieve current driver based on authenticated PID
            String currentDriverPid = securityUtils.getCurrentDriverId();
            Driver driver = driverRepository.findByPid(currentDriverPid)
                    .orElseThrow(() -> new DriverException(
                            DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                            DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                    ));

            // Step 7: Ensure driver hasn't already linked this social provider

            if (driverSocialAppService.existsByDriverIdAndSocialAuthProviderId(driver.getId(), provider.getId())) {
                throw new DriverException(
                        DriverStatusDictionary.DRIVER_SOCIAL_ACCOUNT_ALREADY_EXIST.getMessage(),
                        DriverStatusDictionary.DRIVER_SOCIAL_ACCOUNT_ALREADY_EXIST.getStatusCode()
                );
            }

            // Step 8: Create and persist new DriverSocialApp entity

            DriverSocialAppDTO driverSocialAppDTO = driverSocialAppService.createDriverSocialApp(driver, provider, socialUid);

            // Step 9: Update email if Google linked
            if (provider.getProviderName().equalsIgnoreCase(AppConstants.FIREBASE_TOKEN_AUTH_PROVIDER_GOOGLE)) {
                String email = extractIdentityValue(decodedToken, AppConstants.FIREBASE_TOKEN_AUTH_PROVIDER_EMAIL);
                updatedDriverByLinkedGoogleEmail(driver, email);
                log.info("Linked Google account for driver [{}]", driver.getEmail());
            }

            return driverSocialAppDTO;

        } catch (FirebaseAuthException e) {
            // Firebase token verification failed
            log.error("Firebase authentication failed: {}", e.getMessage(), e);
            throw new DriverException(
                    DriverStatusDictionary.FIREBASE_AUTHENTICATION_EXCEPTION.getMessage(),
                    DriverStatusDictionary.FIREBASE_AUTHENTICATION_EXCEPTION.getStatusCode()
            );
        }
    }

    @Override
    public void disconnectSocialAccount(String socialAuthProviderName) throws DriverException {

        // Step 1: Retrieve and validate the social authentication provider from the database.
        // The provider name is normalized with ".com" to match stored entries (e.g., "google.com").
        SocialLoginAuthProvider provider = socialLoginAuthProviderService
                .findByProviderNameIgnoreCase(socialAuthProviderName.concat(".com"))
                .orElseThrow(() -> new DriverException(
                        DriverStatusDictionary.SOCIAL_AUTH_PROVIDER_NOT_FOUND.getMessage(),
                        DriverStatusDictionary.SOCIAL_AUTH_PROVIDER_NOT_FOUND.getStatusCode()
                ));

        // Step 2: Retrieve the currently authenticated driver using the PID from the security context.
        String currentDriverPid = securityUtils.getCurrentDriverId();
        Driver driver = driverRepository.findByPid(currentDriverPid)
                .orElseThrow(() -> new DriverException(
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                ));

        // Step 3: Check if a social link exists for this driver and provider.
        Optional<DriverSocialApp> driverSocialAppOptional =
                driverSocialAppService.findByDriverIdAndSocialAuthProviderId(driver.getId(), provider.getId());

        if (driverSocialAppOptional.isPresent()) {
            // Step 4: Delete the existing driver social link.
            driverSocialAppService.deleteDriverSocialApp(driverSocialAppOptional.get());

            // Step 5: If the provider is Google, clear the linked Google email.
            if (provider.getProviderName().equalsIgnoreCase(AppConstants.FIREBASE_TOKEN_AUTH_PROVIDER_GOOGLE)) {
                updatedDriverByLinkedGoogleEmail(driver, null);
                log.info("Successfully unlinked Google account for driver [{}]", driver.getEmail());
            }

        } else {
            // No linked social account found for the driver and provider.
            throw new DriverException(
                    DriverStatusDictionary.DRIVER_SOCIAL_APP_NOT_FOUND.getMessage(),
                    DriverStatusDictionary.DRIVER_SOCIAL_APP_NOT_FOUND.getStatusCode()
            );
        }
    }

    /**
     * Updates the driver's email and verification timestamp when a Google account is linked.
     *
     * @param driver the {@link Driver} entity to update
     * @param email  the verified Google account email
     */
    private void updatedDriverByLinkedGoogleEmail(Driver driver, String email) {
        driver.setEmail(email);
        driver.setEmailVerifiedAt(Instant.now());
        driverRepository.save(driver);
    }

    /**
     * Extracts and validates the sign-in provider from Firebase token claims.
     *
     * @param token the decoded {@link FirebaseToken} instance.
     * @return the sign-in provider name (e.g., "google.com", "facebook.com").
     * @throws DriverException if provider information is missing or invalid.
     */
    private String signInProviderFromFirebaseToken(FirebaseToken token) throws DriverException {
        Map<String, Object> firebaseClaims = getFirebaseClaims(token);
        String signInProvider = (String) firebaseClaims.get(SIGN_IN_PROVIDER);

        log.debug("Extracted signInProvider from Firebase claims: {}", signInProvider);

        if (signInProvider == null || signInProvider.isBlank()) {
            throw new DriverException(
                    DriverStatusDictionary.SOCIAL_AUTH_PROVIDER_NOT_FOUND.getMessage(),
                    DriverStatusDictionary.SOCIAL_AUTH_PROVIDER_NOT_FOUND.getStatusCode()
            );
        }

        return signInProvider;
    }

    /**
     * Extracts Firebase claims from the token
     */
    private Map<String, Object> getFirebaseClaims(FirebaseToken token) throws DriverException {
        Object firebaseObj = token.getClaims().get(FIREBASE);
        if (firebaseObj == null) {
            throw new DriverException(
                    DriverStatusDictionary.FIREBASE_AUTHENTICATION_EXCEPTION.getMessage(),
                    DriverStatusDictionary.FIREBASE_AUTHENTICATION_EXCEPTION.getStatusCode());
        }

        if (!(firebaseObj instanceof Map)) {
            throw new DriverException(
                    DriverStatusDictionary.FIREBASE_AUTHENTICATION_EXCEPTION.getMessage(),
                    DriverStatusDictionary.FIREBASE_AUTHENTICATION_EXCEPTION.getStatusCode());
        }

        @SuppressWarnings("unchecked") Map<String, Object> claims = (Map<String, Object>) firebaseObj;
        return claims;
    }

    /**
     * Extracts a specific value (UID or email) from Firebase identities based on the provider.
     *
     * @param token    The decoded {@link FirebaseToken}
     * @param provider The social provider name (e.g., "google.com")
     * @return The extracted UID or email string
     * @throws DriverException if identities or provider data are missing
     */
    private String extractIdentityValue(FirebaseToken token, String provider) throws DriverException {
        Map<String, Object> firebaseClaims = getFirebaseClaims(token);

        @SuppressWarnings("unchecked")
        Map<String, Object> identities = (Map<String, Object>) firebaseClaims.get(IDENTITIES);

        if (identities == null || identities.isEmpty()) {
            throw new DriverException(
                    DriverStatusDictionary.IDENTITIES_NOT_FOUND.getMessage(),
                    DriverStatusDictionary.IDENTITIES_NOT_FOUND.getStatusCode()
            );
        }

        @SuppressWarnings("unchecked")
        List<String> providerValues = (List<String>) identities.get(provider.toLowerCase());

        if (providerValues == null || providerValues.isEmpty()) {
            throw new DriverException(
                    DriverStatusDictionary.PROVIDER_UID_MISSING.getMessage(),
                    DriverStatusDictionary.PROVIDER_UID_MISSING.getStatusCode()
            );
        }

        return providerValues.getFirst(); // Return the first element (UID or email)
    }

    /**
     * Generates a temporary download URL for a driver's profile picture.
     *
     * @param profilePicturePath The stored path of the profile picture (e.g., S3/MinIO path)
     * @return The presigned download URL if path exists, otherwise null
     */
    private String getProfilePictureUrl(String profilePicturePath) throws IOException {
        if (profilePicturePath == null) {
            return null;
        }
        return fileManagerService.downloadLinkGenerate(profilePicturePath, 120L);
    }

    @Override
    public void incrementTripsCompleted(String driverId) {
        driverRepository.incrementTotalTripsCompleted(driverId);
        log.info("Successfully incremented total trips completed for driverId={}", driverId);
    }

    @Override
    public boolean areAllOngoingRidesComplete(String driverId) {
        // Dummy implementation - returns true for now
        // TODO: Implement actual logic to check if all ongoing rides are complete
        log.debug("Checking ongoing rides for driverId={} - dummy implementation returning true", driverId);
        return true;
    }

    @Override
    public boolean areAllScheduledRidesCancelled(String driverId) {
        // Dummy implementation - returns true for now
        // TODO: Implement actual logic to check if all scheduled rides are cancelled
        log.debug("Checking scheduled rides for driverId={} - dummy implementation returning true", driverId);
        return true;
    }
//
//    @Override
//    public DeletionConditionCheckResponse checkDeletionConditions() throws DriverException {
//        String driverId = securityUtils.getCurrentDriverId();
//        boolean ongoingRidesComplete = areAllOngoingRidesComplete(driverId);
//        boolean scheduledRidesCancelled = areAllScheduledRidesCancelled(driverId);
//        boolean canProceed = ongoingRidesComplete && scheduledRidesCancelled;
//
//        String message;
//        if (canProceed) {
//            message = "All conditions met. You can proceed with account deletion.";
//        } else {
//            StringBuilder messageBuilder = new StringBuilder("Cannot proceed with deletion. ");
//            if (!ongoingRidesComplete) {
//                messageBuilder.append("All ongoing rides must be completed. ");
//            }
//            if (!scheduledRidesCancelled) {
//                messageBuilder.append("All scheduled rides must be cancelled.");
//            }
//            message = messageBuilder.toString().trim();
//        }
//
//        return DeletionConditionCheckResponse.builder()
//                .canProceedWithDeletion(canProceed)
//                .allOngoingRidesComplete(ongoingRidesComplete)
//                .allScheduledRidesCancelled(scheduledRidesCancelled)
//                .message(message)
//                .build();
//    }
//
//    @Override
//    public DeletionReasonResponse getDeletionReasonQuestions() {
//        List<DeletionReasonResponse.DeletionReasonItem> reasons =
//                java.util.Arrays.stream(DeletionReason.values())
//                        .map(reason -> DeletionReasonResponse.DeletionReasonItem.builder()
//                                .id(reason.getId())
//                                .displayText(reason.getLabel())
//                                .build())
//                        .toList();
//
//        return DeletionReasonResponse.builder()
//                .reasons(reasons)
//                .build();
//    }

    @Override
    public void requestAccountDeletion(AccountDeletionRequest request) throws DriverException {
        String driverId = securityUtils.getCurrentDriverId();

        // Convert DeletionReason enum list to string list
        List<String> deletionReasonsList = request.getDeletionReasons().stream()
                .map(DeletionReason::name)
                .toList();

        Driver driver = driverRepository.findByPid(driverId)
                .orElseThrow(() -> new DriverException(
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                ));

        if (driver.getDeletionRequestedAt() != null) {
            log.info("Driver {} has already requested deletion at {}", driverId, driver.getDeletionRequestedAt());
            return;
        }

        // Validate ongoing rides
        if (!areAllOngoingRidesComplete(driverId)) {
            throw new DriverException(
                    DriverStatusDictionary.ONGOING_RIDES_NOT_COMPLETE.getMessage(),
                    DriverStatusDictionary.ONGOING_RIDES_NOT_COMPLETE.getStatusCode()
            );
        }

        // Validate scheduled rides
        if (!areAllScheduledRidesCancelled(driverId)) {
            throw new DriverException(
                    DriverStatusDictionary.SCHEDULED_RIDES_NOT_CANCELLED.getMessage(),
                    DriverStatusDictionary.SCHEDULED_RIDES_NOT_CANCELLED.getStatusCode()
            );
        }

        // Validate OTP if mobile number exists
        if (driver.getMobileNumber() != null && !driver.getMobileNumber().isEmpty()) {
            try {
                String driverHash = hashingUtils.hashSecretBase(
                        driver.getMobileNumber() + otpProperties.getSharedSecret().getIdentifier(),
                        otpProperties.getHashing().getSecret()
                );
                String deviceHash = hashingUtils.hashSecretBase(
                        request.getDeviceId() + otpProperties.getSharedSecret().getDevice(),
                        otpProperties.getHashing().getSecret()
                );

                OtpVerificationDTO otpParams = OtpVerificationDTO.builder()
                        .driverIdentifierHash(driverHash)
                        .deviceIdentifierHash(deviceHash)
                        .otp(request.getOtp())
                        .build();

                otpUtils.validateOtp(otpParams);
                log.info("OTP validated successfully for driverId={}", driverId);
            } catch (OtpVerificationException e) {
                log.warn("OTP validation failed for driverId={}", driverId, e);
                throw new DriverException(
                        DriverStatusDictionary.INVALID_OTP.getMessage(),
                        DriverStatusDictionary.INVALID_OTP.getStatusCode()
                );
            } catch (ConfigurationException e) {
                log.error("Configuration error during OTP validation for driverId={}", driverId, e);
                throw new DriverException(
                        GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getMessage(),
                        GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getStatusCode()
                );
            }
        }

        // Store deletion reasons as JSON string
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String deletionReasonsJson = objectMapper.writeValueAsString(deletionReasonsList);

            // Set deletion request details
            driver.setDeletionRequestedAt(Instant.now());
            driver.setDeletionReasons(deletionReasonsJson);
            driver.setDeletionFeedback(request.getFeedback());
            driver.setAccountStatus(AccountStatus.REQUESTED_FOR_DELETION);
            driverRepository.save(driver);

            log.info("Account deletion requested for driverId={}, reasons={}, account status set to REQUEST_FOR_DELETION, grace period ends in {} days",
                    driverId, deletionReasonsJson, deletionGracePeriodDays);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            log.error("Error serializing deletion reasons for driverId={}", driverId, e);
            throw new DriverException(
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getStatusCode()
            );
        }
    }


    @Override
    public void permanentlyDeleteDriver(String driverId) throws DriverException {
        try {
            Driver driver = driverRepository.findByPid(driverId)
                    .orElseThrow(() -> new DriverException(
                            DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                            DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                    ));

            // Soft delete: Clear sensitive data and mark account as deleted
            driver.setMobileNumber(null);
            driver.setEmail(null);
            driver.setFullName(null);
            driver.setProfilePicturePath(null);
            driver.setAccountStatus(AccountStatus.DELETE); // Mark as permanently deleted

            driverRepository.save(driver);
            log.info("Driver account permanently deleted (soft delete) for driverId={}, AccountStatus set to DELETE", driverId);
        } catch (DataAccessException e) {
            log.error("Database error while permanently deleting driverId={}", driverId, e);
            throw new DriverException(
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getStatusCode()
            );
        } catch (Exception e) {
            log.error("Unexpected error while permanently deleting driverId={}", driverId, e);
            throw new DriverException(
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getStatusCode()
            );
        }
    }

    @Override
    public void updatedDriverForReLogin(String driverId) throws DriverException {
        try {

            Driver driver = driverRepository.findByPid(driverId)
                    .orElseThrow(() -> new DriverException(
                            DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                            DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                    ));

            // Update driver fields for re-login
            driver.setAccountStatus(AccountStatus.ACTIVE);
            driver.setDeletionRequestedAt(null);
            driver.setDeletionReasons(null);
            driver.setDeletionFeedback(null);

            driverRepository.save(driver);
            log.info("Driver with account status updated for re-login. driverId={}, AccountStatus={}", driverId, driver.getAccountStatus());
        } catch (Exception ex) {
            log.warn("Failed to update driver account status for re-login. driverId={}", driverId, ex);
            throw new DriverException(
                    DriverStatusDictionary.UPDATED_FAILED_ACCOUNT_STATUS_FOR_RE_LOGIN.getMessage(),
                    DriverStatusDictionary.UPDATED_FAILED_ACCOUNT_STATUS_FOR_RE_LOGIN.getStatusCode()
            );
        }
    }

}