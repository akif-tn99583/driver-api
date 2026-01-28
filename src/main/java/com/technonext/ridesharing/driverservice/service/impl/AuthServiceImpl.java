package com.technonext.ridesharing.driverservice.service.impl;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.technonext.ridesharing.driverservice.annotation.RateLimit;
import com.technonext.ridesharing.driverservice.config.properties.OtpProperties;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.AuthStatusDictionary;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.DriverStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.*;
import com.technonext.ridesharing.driverservice.model.dto.internal.*;
import com.technonext.ridesharing.driverservice.model.dto.request.*;
import com.technonext.ridesharing.driverservice.model.dto.response.*;
import com.technonext.ridesharing.driverservice.model.entity.*;
import com.technonext.ridesharing.driverservice.model.enums.*;
import com.technonext.ridesharing.driverservice.model.mapper.DriverMapper;
import com.technonext.ridesharing.driverservice.security.config.TokenProperties;
import com.technonext.ridesharing.driverservice.security.constants.AuthorityConstants;
import com.technonext.ridesharing.driverservice.security.jwt.JwtTokenProvider;
import com.technonext.ridesharing.driverservice.security.otp.OtpUtils;
import com.technonext.ridesharing.driverservice.security.util.HashingUtils;
import com.technonext.ridesharing.driverservice.security.util.SecurityUtils;
import com.technonext.ridesharing.driverservice.service.*;
import com.technonext.ridesharing.driverservice.util.AuthoritiesUtil;
import com.technonext.ridesharing.driverservice.util.ClientInfoUtils;
import com.technonext.ridesharing.driverservice.util.DateTimeUtils;
import com.technonext.ridesharing.driverservice.util.MaskingUtils;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

import static com.technonext.ridesharing.driverservice.constant.AppConstants.*;

@Service
@Log4j2
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {
    private final OtpUtils otpUtils;
    private final HashingUtils hashingUtils;
    private final OtpProperties otpProperties;
    private final JwtTokenProvider jwtTokenProvider;
    private final DriverService driverService;
    private final RefreshTokenService refreshTokenService;
    private final FleetService fleetService;
    private final MaskingUtils maskingUtils;
    private final PendingRegistrationService pendingRegistrationService;
    private final DriverSocialAppService driverSocialAppService;
    private final SocialLoginAuthProviderService socialLoginAuthProviderService;
    private final DriverMapper driverMapper;
    private final AccountLinkAttemtService accountLinkAttemtService;
    private final NotificationService notificationService;
    private final SessionService sessionService;
    private final AuditService auditService;
    private final TokenProperties tokenProperties;
    private final SecurityUtils securityUtils;

    private final StringRedisTemplate redisTemplate;


    // ------------------------------------------------------------------------
    // Main Service Methods
    // ------------------------------------------------------------------------

    /**
     * Generates OTP for mobile number authentication.
     * Validates request, creates OTP secrets, and stores generated OTP.
     *
     * @param request mobile login request containing mobile number and device ID
     * @return OTP response with generation timestamp and otpExpiration details
     * @throws AuthenticationException if OTP generation fails or configuration is invalid
     **/

    @RateLimit(types = {RateLimitType.UNIQUE_IDENTIFIER, RateLimitType.DEVICE_ID})
    @Override
    public OtpResponse sendOtpToMobile(MobileLoginRequest request)
            throws AuthenticationException {

        String mobileNumber = request.getMobileNumber();
        String maskedMobile = maskingUtils.maskMobileNumber(mobileNumber);
        log.info("Generating OTP for identifier number: {}", maskedMobile);

        try {
            // Generate hashed secrets using identifier number and device ID
            String identifier = request.getMobileNumber();
            String deviceId = request.getDeviceId();
            OtpSecrets secrets = createOtpSecrets(identifier, deviceId);

            // Check if OTP generation is allowed
            validateOtpGenerationAllowed(secrets);

            String loginSessionId = UUID.randomUUID().toString();

            // Generate the OTP and store it (e.g., Redis)
            OtpResponse response = generateAndStoreNewOtp(secrets, loginSessionId);

            log.info("OTP generation successful for mobile: {}", maskedMobile);

            DriverLoginRecord loginRecord = buildDriverLoginRecord(request, loginSessionId);
            driverService.saveLoginRecordAsync(loginRecord);
            notificationService.publishOtpToMobile(mobileNumber, response.getOtp());
            return response;

        } catch (ConfigurationException | OtpGenerationException e) {
            log.warn("OTP generation failed for mobile: {}", maskedMobile, e);
            throw new AuthenticationException(e.getMessage(), e.getErrorCode());
        }
    }

    /**
     * Generates OTP for email authentication.
     * Validates request, creates OTP secrets, and stores generated OTP.
     *
     * @param request email login request containing email and device ID
     * @return OTP response with generation timestamp and expiration details
     * @throws AuthenticationException if OTP generation fails or configuration is invalid
     */
    @RateLimit(types = {RateLimitType.UNIQUE_IDENTIFIER, RateLimitType.DEVICE_ID})
    @Override
    public OtpResponse sendOtpToEmail(EmailLoginRequest request)
            throws AuthenticationException {

        String email = request.getEmail().trim().toLowerCase();
        String maskedEmail = maskingUtils.maskEmail(email);
        log.info("Generating OTP for email: {}", maskedEmail);

        try {
            // Generate hashed secrets using email and device ID
            String identifier = request.getEmail().trim().toLowerCase();
            String deviceId = request.getDeviceId();

            OtpSecrets secrets = createOtpSecrets(identifier, deviceId);

            // Check if OTP generation is allowed
            validateOtpGenerationAllowed(secrets);

            String loginSessionId = UUID.randomUUID().toString();

            // Generate the OTP and store it (e.g., Redis)
            OtpResponse response = generateAndStoreNewOtp(secrets, loginSessionId);

            log.info("OTP generation successful for email: {}", maskedEmail);

            DriverLoginRecord loginRecord = buildDriverLoginRecordForEmail(request, loginSessionId);
            driverService.saveLoginRecordAsync(loginRecord);
            notificationService.publishOtpToEmail(email, response.getOtp());
            return response;

        } catch (ConfigurationException | OtpGenerationException e) {
            log.warn("OTP generation failed for email: {}", maskedEmail, e);
            throw new AuthenticationException(e.getMessage(), e.getErrorCode());
        }
    }


    private DriverLoginRecord buildDriverLoginRecordForEmail(EmailLoginRequest request, String loginSessionId) {
        return DriverLoginRecord.builder()
                .identifierType(request.getIdentifierType().name())
                .identifier(request.getEmail().trim().toLowerCase())
                .loginSessionId(loginSessionId)
                .eventTimestamp(Instant.now())
                .eventType("OTP_REQUESTED")
                .loginChannel(request.getLoginChannel())
                .loginMedium(request.getLoginMedium())
                .campaignName(request.getCampaignName())
                .preferredLanguage(request.getPreferredLanguage())
                .country(request.getCountry())
                .deviceType(request.getDeviceType())
                .osVersion(request.getOsVersion())
                .appVersion(request.getAppVersion())
                .referralLogin(request.getReferralLogin())
                .referrerDriverId(request.getReferrerDriverId())
                .build();
    }


    private DriverLoginRecord buildDriverLoginRecord(MobileLoginRequest request, String loginSessionId) {
        return DriverLoginRecord.builder()
                .identifierType(request.getIdentifierType().name())
                .identifier(request.getMobileNumber())
                .loginSessionId(loginSessionId)
                .eventTimestamp(Instant.now())
                .eventType("OTP_REQUESTED")
                .loginChannel(request.getLoginChannel())
                .loginMedium(request.getLoginMedium())
                .campaignName(request.getCampaignName())
                .preferredLanguage(request.getPreferredLanguage())
                .country(request.getCountry())
                .deviceType(request.getDeviceType())
                .osVersion(request.getOsVersion())
                .appVersion(request.getAppVersion())
                .referralLogin(request.getReferralLogin())
                .referrerDriverId(request.getReferrerDriverId())
                .build();
    }


    private DriverLoginRecord buildDriverLoginRecord(MobileOtpVerificationRequest request) {
            Instant now = Instant.now();
            return DriverLoginRecord.builder()
                    .identifierType("MOBILE")
                    .identifier(request.getMobileNumber())
                    .loginSessionId(request.getLoginSessionId())
                    .eventTimestamp(Instant.now())
                    .eventType("OTP_VERIFIED")
                    .firstLoginAt(now)
                    .mobileVerified(true)
                    .mobileVerificationAt(now)
                    .build();

    }


    /**
     * Verifies mobile OTP and authenticates driver.
     * Validates OTP, finds or registers driver, and generates authentication tokens.
     *
     * @param request OTP verification request with identifier number, OTP, and device ID
     * @return authentication response containing access token, refresh token, and driver details
     * @throws AuthenticationException if OTP verification fails, driver operations fail, or token generation fails
     **/
    @Override
    public AuthenticationResponse verifyMobileOtpAndAuthenticate(MobileOtpVerificationRequest request) throws AuthenticationException {
        try {
            String mobileNumber = request.getMobileNumber();
            String maskedMobile = maskingUtils.maskMobileNumber(mobileNumber);
            log.info("Verifying OTP for mobile: {}", maskedMobile);

            // Verify OTP for mobile
            OtpVerificationDTO params = createOtpVerificationParams(request);
            otpUtils.validateOtp(params);
            log.info("Mobile OTP verification successful for mobile number: {}", maskedMobile);

            // Find or register a driver
            Optional<DriverDTO> driverOpt = driverService.findByMobileNumber(mobileNumber);
            DriverDTO driver = findOrRegisterDriver(mobileNumber, driverOpt);
            log.debug("Driver found or registered with ID: {}", driver.getDriverId());

            ClientInfo clientInfo = ClientInfoUtils.getClientInfo();

            String ipAddress = clientInfo.getIpAddress();
            String userAgent = clientInfo.getUserAgent();

            log.debug("Resolved IP={}, UA={}", ipAddress, userAgent);

            // create session
            SessionMetadata session = sessionService.createNewSession(
                    driver.getDriverId(),
                    request.getDeviceId(),
                    ipAddress,
                    userAgent
            );


            int tokenVersion = session.getTokenVersion();
            log.debug("Token version for driver {} is {}", driver.getDriverId(), tokenVersion);

            // Generate access & refresh tokens
            AuthenticationResponse authResponse = generateAuthenticationResponse(
                    request.getDeviceId(),
                    driver,
                    session.getSessionId(),
                    tokenVersion
            );

            // Store refresh token hash and audit tokens
            refreshTokenService.storeRefreshTokenHash(driver.getDriverId(), authResponse.getRefreshToken());
            auditTokens(authResponse.getAccessToken(), authResponse.getRefreshToken(), AuditEventType.TOKEN_ISSUED, ipAddress, userAgent);

            // Delete OTP Redis key
            otpUtils.deleteOtpKey(params);

            // Save login record asynchronously (non-blocking) for OTP verification
            if (driverOpt.isEmpty()) {
                DriverLoginRecord loginRecord = buildDriverLoginRecord(request);
                driverService.saveLoginRecordAsync(loginRecord);
            }

            return authResponse;

        } catch (ConfigurationException | OtpVerificationException | TokenException | DriverException | SessionConflictException e) {
            throw new AuthenticationException(e.getMessage(), e.getErrorCode());
        }
    }



    /**
     * Handles the process of verifying an OTP for adding a mobile number and authenticating the user.
     * <p>
     * Flow:
     * 1. Extract pending registration and device details from the provided JWT token.
     * 2. Retrieve pending registration and any associated account link attempt.
     * 3. Verify the provided OTP for the mobile number.
     * 4. Link the mobile number to the driver account.
     * 5. Update the pending registration status.
     * 6. Generate and return an authentication response.
     *
     * @param request The OTP verification request containing the mobile number and OTP.
     * @param token   The JWT token containing pending registration and device details.
     * @return AuthenticationResponse containing driver authentication details.
     * @throws AuthenticationException if OTP verification fails or data is invalid.
     */
    public AuthenticationResponse addMobileVerifyOtpAndAuthenticate(
            @Valid AddMobileOtpVerificationRequest request, String token) throws AuthenticationException {
        try {
            log.info("=== Starting Add Mobile OTP Verification & Authentication Process ===");

            // ------------------------------------------------------------
            // Step 1: Extract and log token details
            // ------------------------------------------------------------
            String pendingRegistrationId = jwtTokenProvider.getPendingRegistrationIdFromToken(token);
            String deviceId = jwtTokenProvider.getDeviceIdFromToken(token);
            log.debug("Extracted from token - PendingRegistrationId: {}, DeviceId: {}", pendingRegistrationId, deviceId);

            // ------------------------------------------------------------
            // Step 2: Retrieve pending registration & account link attempt
            // ------------------------------------------------------------
            PendingRegistration pendingRegistration = pendingRegistrationService.findByPID(pendingRegistrationId);
            String mobileNumber = request.getMobileNumber();

            // ------------------------------------------------------------
            // Step 3: Verify OTP
            // ------------------------------------------------------------
            String maskedMobile = maskingUtils.maskMobileNumber(mobileNumber);
            log.info("Verifying OTP for mobile: {}", maskedMobile);

            OtpVerificationDTO params = createOtpVerificationParamsForAddMobile(request, mobileNumber, deviceId);
            otpUtils.validateOtp(params);

            log.info("OTP verification successful for mobile: {}", maskedMobile);

            // ------------------------------------------------------------
            // Step 4: Delete OTP key from Redis
            // ------------------------------------------------------------
            otpUtils.deleteOtpKey(params);
            log.debug("OTP Redis key deleted for mobile: {}", maskedMobile);

            // ------------------------------------------------------------
            // Step 5: Link account & update driver info
            // ------------------------------------------------------------
            Optional<DriverDTO> driverDTOOptional = driverService.findByMobileNumber(mobileNumber);
            DriverDTO updatedDriverDto = null;

            if (driverDTOOptional.isPresent()) {
                updatedDriverDto = linkedDriverAccount(pendingRegistration, mobileNumber);
                log.info("Driver account linked successfully with mobile: {}", maskedMobile);

            } else {
                updatedDriverDto = createDriverFromPendingRegistration(pendingRegistration, mobileNumber);
                pendingRegistrationService.updatedByStatus(pendingRegistration, PendingRegistrationStatus.SAVE_DONE);
            }

            ClientInfo clientInfo = ClientInfoUtils.getClientInfo();

            String ipAddress = clientInfo.getIpAddress();
            String userAgent = clientInfo.getUserAgent();

            log.debug("Resolved IP={}, UA={}", ipAddress, userAgent);

            // Enforce single-device login
            SessionMetadata session = sessionService.createNewSession(updatedDriverDto.getDriverId(), deviceId, ipAddress, userAgent);

            int tokenVersion = session.getTokenVersion();
            log.debug("Token version for driver {} is {}", updatedDriverDto.getDriverId(), tokenVersion);

            // Generate access & refresh tokens
            AuthenticationResponse authResponse = generateAuthenticationResponse(
                    deviceId,
                    updatedDriverDto,
                    String.valueOf(session.getSessionId()),
                    tokenVersion
            );

            // Store refresh token hash and audit tokens
            refreshTokenService.storeRefreshTokenHash(updatedDriverDto.getDriverId(), authResponse.getRefreshToken());
            auditTokens(authResponse.getAccessToken(), authResponse.getRefreshToken(), AuditEventType.TOKEN_ISSUED, ipAddress, userAgent);

            return authResponse;

        } catch (DriverException | PendingRegistrationException | ConfigurationException |
                 OtpVerificationException | TokenException e) {
            log.error("Error during add mobile verification & authentication: {}", e.getMessage(), e);
            throw new AuthenticationException(e.getMessage(), e.getErrorCode());
        } catch (SessionConflictException e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * Links an existing driver account based on the pending registration type.
     * <p>
     * If the registration is an email login, the driver's account is updated
     * with the pending registration details and the account link status is marked as successful.
     * If it is a social login, a social app record is created for the driver.
     *
     * @param pendingRegistration the pending registration entity
     * @param mobileNumber        the mobile number associated with the registration
     * @return the updated DriverDTO
     * @throws DriverException if driver update or linking fails
     */
    private DriverDTO linkedDriverAccount(PendingRegistration pendingRegistration,
                                          String mobileNumber) throws DriverException {

        AccountLinkAttempt accountLinkAttempt = accountLinkAttemtService.findByMobileNumberAndPendingRegistrationIdAndStatus(
                        mobileNumber, pendingRegistration.getId(), AccountLinkStatus.CONFIRMED
                );

        Driver driver = accountLinkAttempt.getDriver();
        Driver updatedDriver;

        if (pendingRegistration.isEmailLogin()) {
            log.info("Updating driver from email login for driver ID: {}", driver.getId());
            updatedDriver = driverService.updateDriverByConfirmedLinked(driver, pendingRegistration);
            log.info("Driver updated with ID: {}", updatedDriver.getPid());
            accountLinkAttemtService.updatedByStatus(accountLinkAttempt, AccountLinkStatus.LINKED_SUCCESSFULLY.name());
            log.info("Account link status updated to LINKED for driver ID: {}", driver.getId());
            pendingRegistrationService.updatedByStatus(pendingRegistration, PendingRegistrationStatus.SAVE_DONE);

        } else {
            log.info("Creating new driver social app record for driver ID: {}", driver.getId());
            driverSocialAppService.createNewDriverSocialApp(pendingRegistration, driver);
            accountLinkAttemtService.updatedByStatus(accountLinkAttempt, AccountLinkStatus.LINKED_SUCCESSFULLY.name());
            updatedDriver = driver; // No update in entity, use same reference
            pendingRegistrationService.updatedByStatus(pendingRegistration, PendingRegistrationStatus.SAVE_DONE);
        }

        DriverAccountStatusResponse accountStatus = addDriverAccountStatus(updatedDriver);
        DriverDTO updatedDriverDto = driverMapper.toDriverDto(updatedDriver);
        updatedDriverDto.setAccountStatus(accountStatus.getAccountStatus());
        return updatedDriverDto;
    }

    /**
     * Creates a new driver account from the pending registration details.
     * <p>
     * If the registration is an email login, a new driver is created using both
     * the mobile number and registration details. If it is a social login, a
     * driver is created by mobile and a social app record is linked.
     * Additionally, a fleet is created for the new driver.
     *
     * @param pendingRegistration the pending registration entity
     * @param mobileNumber        the mobile number associated with the registration
     * @return the newly created DriverDTO
     * @throws DriverException if driver creation fails
     */
    public DriverDTO createDriverFromPendingRegistration(PendingRegistration pendingRegistration,
                                                         String mobileNumber) throws DriverException {
        Driver createdDriver;

        if (pendingRegistration.isEmailLogin()) {
            createdDriver = driverService.createNewDriver(mobileNumber, pendingRegistration);
            log.info("Successfully created driver with ID: {}", createdDriver.getPid());
        } else {
            createdDriver = driverService.createDriverByMobile(mobileNumber);
            log.info("Creating new driver social app record for driver ID: {}", createdDriver.getId());
            driverSocialAppService.createNewDriverSocialApp(pendingRegistration, createdDriver);
        }

        addDriverAccountStatus(createdDriver);

        DriverAccountStatusResponse accountStatus = addDriverAccountStatus(createdDriver);
        DriverDTO updatedDriverDto = driverMapper.toDriverDto(createdDriver);
        updatedDriverDto.setAccountStatus(accountStatus.getAccountStatus());
        // 🚀 Call fleet creation asynchronously
        createFleetAsync(createdDriver.getPid(), createdDriver.getMobileNumber());
        return updatedDriverDto;
    }

    /**
     * Add the driver's account status.
     *
     * @param driver the driver whose status should be added
     */
    private DriverAccountStatusResponse addDriverAccountStatus(Driver driver) throws DriverException {
        DriverAccountStatusResponse status = driverService.getDriverStatusById(driver.getPid());
        log.info("Driver account status: {}", status);
        return status;

    }

    @Async
    public void createFleetAsync(String driverId, String mobileNumber) {
        try {
            FleetResponseDTO fleet = fleetService.createFleetForDriver(driverId, mobileNumber);
            log.info("Fleet creation successful for driver {}: {}", driverId, fleet);
        } catch (FleetCreationException e) {
            log.warn("Async fleet creation failed for driver {}: {}", driverId, e.getMessage(), e);
            // Call driver service to store this driver as pending fleet creation
            driverService.createPendingFleetCreation(driverId, mobileNumber, e.getMessage());
        }
    }


    /**
     * Verifies the provided OTP for a given email and authenticates the driver.
     * <p>
     * This method performs the following steps:
     * <ol>
     *   <li>Validates the OTP associated with the given email.</li>
     *   <li>If a pending registration exists for the email, generates an authentication response from it.</li>
     *   <li>If no pending registration exists, checks for an existing driver account:
     *       <ul>
     *           <li>If the driver exists, generates an authentication response.</li>
     *           <li>If the driver does not exist, creates a pending registration, saves the login record asynchronously, and generates an authentication response.</li>
     *       </ul>
     *   </li>
     *   <li>Deletes the OTP key from the cache (e.g., Redis) to prevent reuse.</li>
     * </ol>
     *
     * @param request the OTP verification request containing the email, OTP code, and device ID
     * @return the {@link AuthenticationResponse} containing access token, refresh token, and driver details
     * @throws AuthenticationException if OTP validation fails, driver operations fail, or token generation fails
     */
    @Override
    public AuthenticationResponse verifyEmailOtpAndAuthenticate(EmailOtpVerificationRequest request) throws AuthenticationException {
        try {
            String email = request.getEmail().trim().toLowerCase();
            String maskedEmail = maskingUtils.maskEmail(email);
            log.info("Verifying OTP for email: {}", maskedEmail);

            // OTP verification
            OtpVerificationDTO params = createOtpVerificationParamsForEmail(request);
            otpUtils.validateOtp(params);
            log.info("Email OTP verification successful for email: {}", maskedEmail);

            AuthenticationResponse authResponse;

            // Step 1: Check if driver exists
            Optional<PendingRegistration> pendingRegistration =
                    pendingRegistrationService.findByEmailAndEmailLoginTrue(email);
            Optional<DriverDTO> driverDTO = driverService.findByEmail(email);
            if (driverDTO.isPresent()) {
                DriverDTO existingDriver = driverDTO.get();
                log.debug("Driver found with ID: {}", existingDriver.getDriverId());

                boolean registrationCompleted = existingDriver.getAccountStatus().equals(DriverAccountStatus.REGISTRATION_COMPLETED);
                AuthStatusDictionary status = registrationCompleted
                        ? AuthStatusDictionary.AUTHENTICATION_SUCCESS
                        : AuthStatusDictionary.AUTHENTICATION_SUCCESS_REQUIRED_REGISTRATION;

                ClientInfo clientInfo = ClientInfoUtils.getClientInfo();

                String ipAddress = clientInfo.getIpAddress();
                String userAgent = clientInfo.getUserAgent();

                log.debug("Resolved IP={}, UA={}", ipAddress, userAgent);

                // Enforce single-device login
                SessionMetadata session = sessionService.createNewSession(existingDriver.getDriverId(), request.getDeviceId(), ipAddress, userAgent);

                int tokenVersion = session.getTokenVersion();
                log.debug("Token version for driver {} is {}", existingDriver.getDriverId(), tokenVersion);

                // Generate access & refresh tokens
                authResponse = generateAuthenticationResponseWithResponseStatus(
                        request.getDeviceId(),
                        existingDriver,
                        status,
                        String.valueOf(session.getSessionId()),
                        tokenVersion
                );

                // Store refresh token hash and audit tokens
                refreshTokenService.storeRefreshTokenHash(existingDriver.getDriverId(), authResponse.getRefreshToken());
                auditTokens(authResponse.getAccessToken(), authResponse.getRefreshToken(), AuditEventType.TOKEN_ISSUED, ipAddress, userAgent);
            } else {
                if (pendingRegistration.isEmpty()) {
                    // Step 3: Create pending registration and save login record
                    authResponse = storePendingRegistrationWithJWTToken(request);
                    log.debug("Save data on Pending Registration");

                    DriverLoginRecord loginRecord = buildDriverLoginRecord(request, authResponse);
                    driverService.saveLoginRecordAsync(loginRecord);
                } else {
                    // Step 2: Check if registration is pending
                    authResponse = generateAuthenticationResponseWithResponse(request.getDeviceId(), pendingRegistration.get(), AuthStatusDictionary.EMAIL_OTP_VERIFIED_AND_REQUIRED_MOBILE_NUMBER);
                }
            }

            // Always delete OTP key after verification
            otpUtils.deleteOtpKey(params);

            return authResponse;

        } catch (ConfigurationException | OtpVerificationException | TokenException | DriverException | SessionConflictException e) {
            throw new AuthenticationException(e.getMessage(), e.getErrorCode());
        }
    }


    private DriverLoginRecord buildDriverLoginRecord(EmailOtpVerificationRequest request, AuthenticationResponse authResponse) {
        Instant now = Instant.now();
        return DriverLoginRecord.builder()
                .identifierType(IdentifierType.EMAIL.name())
                .identifier(request.getEmail().trim().toLowerCase())
                .loginSessionId("")
                .eventTimestamp(now)
                .eventType("OTP_VERIFIED_BY_EMAIL")
                .firstLoginAt(now)
                .mobileVerified(true)
                .mobileVerificationAt(now)
                .build();
    }

    private AuthenticationResponse storePendingRegistrationWithJWTToken(EmailOtpVerificationRequest request) throws TokenException {
        PendingRegistrationRequestDto pendingRegistrationRequestDto = buildPendingRegistrationRequestByEmail(request);
        PendingRegistration pendingRegistration = pendingRegistrationService.createPendingRegistration(pendingRegistrationRequestDto);
        return generateAuthenticationResponseWithResponse(request.getDeviceId(), pendingRegistration, AuthStatusDictionary.EMAIL_OTP_VERIFIED_AND_REQUIRED_MOBILE_NUMBER);
    }

    private AuthenticationResponse storePendingRegistrationWithJWTToken(SocialAuthLoginRequest request, String validatedProvider, String socialUId) throws TokenException {
        PendingRegistrationRequestDto pendingRegistrationRequestDto = buildPendingRegistrationRequestBySocialLogin(validatedProvider, socialUId);
        PendingRegistration pendingRegistration = pendingRegistrationService.createPendingRegistration(pendingRegistrationRequestDto);
        return generateAuthenticationResponseWithResponse(request.getDeviceId(), pendingRegistration, AuthStatusDictionary.SOCIAL_LOGIN_SUCCESS_AND_REQUIRED_MOBILE_NUMBER);
    }

    private PendingRegistrationRequestDto buildPendingRegistrationRequestByEmail(EmailOtpVerificationRequest request) {
        return PendingRegistrationRequestDto.builder()
                .email(request.getEmail().trim().toLowerCase())
                .emailLogin(true) // since it's an email login
                .status(PendingRegistrationStatus.PENDING) // or any other default status you use
                .build();
    }

    private PendingRegistrationRequestDto buildPendingRegistrationRequestBySocialLogin(String validatedProvider, String socialUId) {
        return PendingRegistrationRequestDto.builder()
                .socialId(socialUId)
                .socialAuthProvider(validatedProvider)
                .status(PendingRegistrationStatus.PENDING) // or any other default status you use
                .build();
    }


    /**
     * Authenticates a driver using social login providers (Google, Facebook, Apple).
     * Verifies Firebase ID token, validates provider, extracts provider UID,
     * and finds or registers a driver before generating an authentication response.
     *
     * @param request social login request containing provider type, ID token, and device ID
     * @return authentication response with access token, refresh token, and driver details
     * @throws AuthenticationException if Firebase token verification fails, provider validation fails,
     *                                 driver operations fail, or token generation fails
     */
    @Override
    public AuthenticationResponse verifySocialAuthLogin(SocialAuthLoginRequest request)
            throws AuthenticationException {
        try {
            // Step 1: Verify and decode the Firebase ID token
            FirebaseToken decodedToken = verifyFirebaseIdToken(request.getIdToken());
            log.debug("Decoded Firebase token UID: {}", decodedToken.getUid());

            // Step 2: Validate the sign-in provider
            String validatedProvider = validateSignInProvider(decodedToken);
            log.debug("Validated sign-in provider: {}", validatedProvider);

            // Step 3: Extract the provider-specific UID from Firebase claims
            String socialUid = extractProviderUid(decodedToken, validatedProvider);
            log.debug("Extracted provider UID: {}", socialUid);

            // Step 4: Check if a driver exists(By DriverSocialApp)
            Optional<PendingRegistration> pendingRegistration =
                    pendingRegistrationService.findBySocialIdAndSocialAuthProviderAndStatus(
                            socialUid, validatedProvider, PendingRegistrationStatus.PENDING);

            Optional<DriverSocialApp> driverSocialAppOpt =
                    driverSocialAppService.findBySocialIdAndSocialAuthProvider(
                            socialUid, validatedProvider);

            AuthenticationResponse authResponse;

            if (driverSocialAppOpt.isPresent()) {
                // Case 1: Existing driver(By DriverSocialApp) → authenticate directly and return login auth response

                Driver driver = driverSocialAppOpt.get().getDriver();

                DriverDTO driverDTO = driverMapper.toDriverDto(driver);

                boolean registrationCompleted = driverDTO.getAccountStatus().equals(DriverAccountStatus.REGISTRATION_COMPLETED);
                AuthStatusDictionary status = registrationCompleted
                        ? AuthStatusDictionary.AUTHENTICATION_SUCCESS
                        : AuthStatusDictionary.AUTHENTICATION_SUCCESS_REQUIRED_REGISTRATION;

                ClientInfo clientInfo = ClientInfoUtils.getClientInfo();

                String ipAddress = clientInfo.getIpAddress();
                String userAgent = clientInfo.getUserAgent();

                log.debug("Resolved IP={}, UA={}", ipAddress, userAgent);

                // Enforce single-device login
                SessionMetadata session = sessionService.createNewSession(driverDTO.getDriverId(), request.getDeviceId(), ipAddress,
                        userAgent);

                int tokenVersion = session.getTokenVersion();
                log.debug("Token version for driver {} is {}", driverDTO.getDriverId(), tokenVersion);

                // Generate access & refresh tokens
                authResponse = generateAuthenticationResponseWithResponseStatus(
                        request.getDeviceId(),
                        driverDTO,
                        status,
                        String.valueOf(session.getSessionId()),
                        tokenVersion
                );

                // Store refresh token hash and audit tokens
                refreshTokenService.storeRefreshTokenHash(driverDTO.getDriverId(), authResponse.getRefreshToken());
                auditTokens(authResponse.getAccessToken(), authResponse.getRefreshToken(), AuditEventType.TOKEN_ISSUED, ipAddress, userAgent);

            } else if (pendingRegistration.isPresent()) {
                // Case 2: // Pending registration exists → return temporary auth response for required mobile number
                authResponse = generateAuthenticationResponseWithResponse(
                        request.getDeviceId(),
                        pendingRegistration.get(),
                        AuthStatusDictionary.SOCIAL_LOGIN_SUCCESS_AND_REQUIRED_MOBILE_NUMBER
                );

            } else {
                // Case 3: New user → create pending registration and save login record
                authResponse = storePendingRegistrationWithJWTToken(request, validatedProvider, socialUid);
                log.debug("Saved data in Pending Registration");

                DriverLoginRecord loginRecord = buildDriverLoginRecordBySocialLogin(
                        request,
                        socialUid,
                        validatedProvider
                );
                driverService.saveLoginRecordAsync(loginRecord);
            }

            return authResponse;

        } catch (FirebaseAuthException ex) {
            log.warn("Social login failed: {}", ex.getMessage(), ex);
            throw new AuthenticationException(

                    AuthStatusDictionary.SOCIAL_AUTH_EXCEPTION.getMessage(),
                    AuthStatusDictionary.SOCIAL_AUTH_EXCEPTION.getStatusCode()
            );
        } catch (AuthenticationException | TokenException | SessionConflictException | ConfigurationException e) {
            throw new AuthenticationException(e.getMessage(), e.getErrorCode());
        }
    }

    /**
     * Handles the flow for verifying and processing a driver's mobile number
     * and optionally their full name, depending on whether the mobile number
     * is already registered in the system.
     * <p>
     * Scenarios handled:
     * <ul>
     *   <li>If the mobile number is linked to an existing driver, it checks
     *       whether account linking is possible for the given social/email provider.</li>
     *   <li>If the mobile number is new, it triggers OTP generation and stores
     *       the session for future verification.</li>
     * </ul>
     *
     * @param request The incoming request containing the mobile number, device ID,
     *                login identifier (email/social ID), and identifier type.
     * @return {@link AuthenticationResponseForRequiredMobile} containing the status
     * of the verification process and relevant metadata.
     * @throws AuthenticationException If any step of the process fails (driver lookup,
     *                                 pending registration not found, OTP generation failure, etc.).
     */
    @Override
    public AuthenticationResponseForRequiredMobile addMobileNumber(RequiredMobileNoRequest request, String token)
            throws AuthenticationException {

        try {
            String pendingRegistrationId = jwtTokenProvider.getPendingRegistrationIdFromToken(token);
            String deviceId = jwtTokenProvider.getDeviceIdFromToken(token);

            // Prepare the response object to be populated during the flow
            AuthenticationResponseForRequiredMobile authResponse = new AuthenticationResponseForRequiredMobile();

            Optional<Driver> driverByMobile = driverService.findDriverByMobileNumber(request.getMobileNumber());

            if (driverByMobile.isPresent()) {
                PendingRegistration pendingRegistration = pendingRegistrationService.findByPID(pendingRegistrationId);
                processExistingDriver(driverByMobile.get(), request, pendingRegistration, authResponse);
            } else {
                log.info("No driver found for mobile number: {} → Proceeding to OTP generation",
                        maskingUtils.maskMobileNumber(request.getMobileNumber()));
                processNewMobileNumber(request, authResponse, deviceId);
            }

            log.info("Mobile verification flow completed with status: {}", authResponse.getStatusResponse());
            return authResponse;

        } catch (PendingRegistrationException | DriverException | ConfigurationException | OtpGenerationException e) {
            // Wrap and rethrow as AuthenticationException
            log.error("Error during mobile verification: {}", e.getMessage(), e);
            throw new AuthenticationException(e.getMessage(), e.getErrorCode());
        }
    }

    /**
     * Handles the request to link a mobile number with a pending registration.
     * <p>
     * The method extracts the pending registration ID and device ID from the provided token,
     * retrieves the pending registration, and checks if an account link attempt already exists
     * for the given mobile number. If the user wants to link the number, it processes the linking flow.
     * Otherwise, it sets the response status to indicate that linking is not allowed.
     * </p>
     *
     * @param request the request containing the mobile number and the user's preference for linking
     * @param token   the JWT token used to extract the pending registration ID and device ID
     * @return an {@link AuthenticationResponseForLinkedMobile} object containing the status of the linking attempt
     * @throws AuthenticationException if any error occurs during the linking process, such as
     *                                 pending registration not found, configuration issues, or OTP generation failure
     */
    @Override
    public AuthenticationResponseForLinkedMobile wantToLinkMobileNumber(
            LinkedToMobileRequest request, String token) throws AuthenticationException {

        try {
            // Extract pending registration ID and device ID from token
            String pendingRegistrationId = jwtTokenProvider.getPendingRegistrationIdFromToken(token);
            String deviceId = jwtTokenProvider.getDeviceIdFromToken(token);

            // Retrieve the pending registration
            PendingRegistration pendingRegistration = pendingRegistrationService.findByPID(pendingRegistrationId);

            // Fetch the requested mobile number and any existing account link attempt

            AccountLinkAttempt accountLinkAttempt = accountLinkAttemtService.findById(request.getAccountLinkAttemptId());

            String mobileNumber = accountLinkAttempt.getMobileNumber();

            AuthenticationResponseForLinkedMobile authResponse = new AuthenticationResponseForLinkedMobile();

            // Process linking flow if driver wants to link, else set status as not allowed
            if (Boolean.TRUE.equals(request.getWantToLink())) {
                return processLinkingFlow(mobileNumber, deviceId, authResponse, accountLinkAttempt);
            } else {
                createAccountLinkAttempt(accountLinkAttempt.getDriver(), pendingRegistration, mobileNumber, AccountLinkStatus.FAILED.name());
                return buildAuthResponse(authResponse, null, AuthStatusDictionary.NUMBER_NOT_ALLOWED);
            }

        } catch (PendingRegistrationException | ConfigurationException | OtpGenerationException | DriverException | AccountLinkAttemptException e) {
            log.error("Error during linking with mobile: {}", e.getMessage(), e);
            throw new AuthenticationException(e.getMessage(), e.getErrorCode());
        }
    }


    private AuthenticationResponseForLinkedMobile processLinkingFlow(
            String mobileNumber,
            String deviceId,
            AuthenticationResponseForLinkedMobile  authResponse,
            AccountLinkAttempt accountLinkAttempt
    ) throws ConfigurationException, OtpGenerationException {

        AccountLinkAttempt updatedAccountLinkedAttemptByConfirmedAt = accountLinkAttemtService.updatedByConfirmedAt(accountLinkAttempt, Instant.now(), AccountLinkStatus.CONFIRMED.name());

        String maskedMobile = maskingUtils.maskMobileNumber(mobileNumber);
        log.info("Generating OTP for masked mobile: {}", maskedMobile);


        // Create unique OTP secrets per mobile + device
        OtpSecrets secrets = createOtpSecrets(mobileNumber, deviceId);
        log.debug("OTP secrets created successfully for mobile: {}", maskedMobile);

        // Ensure OTP generation is allowed for this number
        validateOtpGenerationAllowed(secrets);
        log.debug("OTP generation allowed for mobile: {}", maskedMobile);

        // Generate and persist OTP
        OtpResponse otpResponse = generateAndStoreNewOtp(secrets, null);
        log.info("OTP generated and stored for mobile: {}", maskedMobile);
        notificationService.publishOtpToMobile(mobileNumber, otpResponse.getOtp());
        return buildAuthResponse(authResponse, otpResponse, AuthStatusDictionary.SENT_MOBILE_OTP);
    }

    public AuthenticationResponseForLinkedMobile buildAuthResponse(AuthenticationResponseForLinkedMobile authResponse,
                                         OtpResponse otpResponse,
                                         AuthStatusDictionary authStatusDictionary) {

        authResponse.setStatusResponse(authStatusDictionary);

        if (otpResponse != null) {
            authResponse.setOtpGenerationTime(otpResponse.getOtpGenerationTime());
            authResponse.setOtpExpirationTime(otpResponse.getOtpExpirationTime());
            authResponse.setOtp(otpResponse.getOtp());
            authResponse.setLoginSessionId(null);
        } else {
            // explicitly clear OTP-related fields
            authResponse.setOtpGenerationTime(null);
            authResponse.setOtpExpirationTime(null);
            authResponse.setOtp(null);
            authResponse.setLoginSessionId(null);
        }
        return authResponse;
    }

    /**
     * Handles the case where the mobile number already belongs to a registered driver.
     * It verifies whether the account can be linked to a new social/email provider
     * and creates an account linking attempt if allowed.
     */
    private void processExistingDriver(Driver driver,
                                       RequiredMobileNoRequest request,
                                       PendingRegistration pendingRegistration,
                                       AuthenticationResponseForRequiredMobile authResponse)
            throws DriverException, PendingRegistrationException {

        log.debug("Checking if account linking is possible for driver ID: {}", driver.getId());


        if (isLinkingPossible(pendingRegistration, driver)) {
            boolean existAccountLinkedAttempt = accountLinkAttemtService.noExistingAccountLinkedAttempt(pendingRegistration.getId(),
                    driver.getId(), AccountLinkStatus.LINK_REQUESTED.name());
            AccountLinkAttempt accountLinkAttempt;
            if (existAccountLinkedAttempt) {
                accountLinkAttempt = createAccountLinkAttempt(driver, pendingRegistration, request.getMobileNumber(), AccountLinkStatus.LINK_REQUESTED.name());
            } else {
                accountLinkAttempt = accountLinkAttemtService.findByPendingRegistrationIdAndDriverIdAndStatus(pendingRegistration.getId(),
                        driver.getId(), AccountLinkStatus.LINK_REQUESTED.name());
            }
            buildAuthResponse(authResponse, null, AuthStatusDictionary.WANT_TO_LINK_MOBILE_NUMBER, accountLinkAttempt.getPid());


        } else {
            log.warn("Account linking not allowed for driver ID: {}", driver.getId());
            AccountLinkAttempt accountLinkAttempt = createAccountLinkAttempt(driver, pendingRegistration, request.getMobileNumber(), AccountLinkStatus.FAILED.name());
            buildAuthResponse(authResponse, null, AuthStatusDictionary.NUMBER_NOT_ALLOWED, accountLinkAttempt.getPid());
        }
    }

    /**
     * Checks if linking a new social/email account is possible for this driver.
     * This is determined by verifying that the provided social/email identifier
     * is not already linked to another driver account.
     *
     * @return true if linking is possible, false otherwise
     */
    private boolean isLinkingPossible(PendingRegistration pendingRegistration, Driver driver) {
        List<String> allowedProviders = socialLoginAuthProviderService.getAllProviderNames();
        log.debug("Allowed social login providers: {}", allowedProviders);

        // Email-based linking check
        if (Objects.nonNull(pendingRegistration.getEmail())) {
            boolean exists = Objects.nonNull(driver.getEmail());
            log.debug("Email {} {} linked to an existing account",
                    pendingRegistration.getEmail(), exists ? "is" : "is not");
            return !exists;
        }

        // Social provider-based linking check
        if (Objects.nonNull(pendingRegistration.getSocialId())) {

            boolean exists = driverSocialAppService.findBySocialAuthProviderAndDriverId(pendingRegistration.getSocialAuthProvider(), driver.getPid()).isPresent();

            log.debug("Social account {} {} linked to an existing account",
                    pendingRegistration.getSocialId(), exists ? "is" : "is not");
            return !exists;
        }

        // If the provider is unknown, assume linking is possible
        log.debug("Provider {} is not in allowed list — assuming linking possible", pendingRegistration.getSocialAuthProvider());
        return true;
    }

    /**
     * Creates an account link attempt record in the database to associate
     * an existing driver with a pending registration entry.
     *
     * @throws PendingRegistrationException if the pending registration is missing
     */
    private AccountLinkAttempt createAccountLinkAttempt(Driver driver,
                                          PendingRegistration pendingRegistration,
                                          String mobileNumber,
                                          String status)
            throws PendingRegistrationException, DriverException {


        // Build and persist the account link attempt
        AccountLinkAttemptRequest accountLinkAttemptRequest = AccountLinkAttemptRequest.builder()
                .driverId(driver.getId())
                .pendingRegistrationId(pendingRegistration.getId())
                .mobileNumber(mobileNumber)
                .responseStatus(status)
                .submittedAt(Instant.now())
                .confirmedAt(null)
                .build();

        AccountLinkAttempt accountLinkAttempt = accountLinkAttemtService.createAccountLinkAttempt(accountLinkAttemptRequest);
        log.info("Account link attempt created successfully for driver ID: {}", driver.getId());
        return accountLinkAttempt;

    }


    /**
     * Handles OTP generation for a mobile number that is not yet associated
     * with any driver account.
     * Steps:
     * <ol>
     *   <li>Create OTP secrets</li>
     *   <li>Validate that OTP generation is allowed</li>
     *   <li>Generate and store OTP in the system</li>
     * </ol>
     */
    private void processNewMobileNumber(RequiredMobileNoRequest request,
                                        AuthenticationResponseForRequiredMobile authResponse, String deviceId)
            throws ConfigurationException, OtpGenerationException {

        String maskedMobile = maskingUtils.maskMobileNumber(request.getMobileNumber());
        log.info("Generating OTP for masked mobile: {}", maskedMobile);

        // Create unique OTP secrets per mobile + device
        OtpSecrets secrets = createOtpSecrets(request.getMobileNumber(), deviceId);
        log.debug("OTP secrets created successfully for mobile: {}", maskedMobile);

        // Ensure OTP generation is allowed for this number
        validateOtpGenerationAllowed(secrets);
        log.debug("OTP generation allowed for mobile: {}", maskedMobile);

        // Generate and persist OTP
        OtpResponse otpResponse = generateAndStoreNewOtp(secrets, null);
        log.info("OTP generated and stored for mobile: {}", maskedMobile);
        notificationService.publishOtpToMobile(request.getMobileNumber(), otpResponse.getOtp());
        buildAuthResponse(authResponse, otpResponse, AuthStatusDictionary.SENT_MOBILE_OTP, null);
    }


    public static void buildAuthResponse(AuthenticationResponseForRequiredMobile authResponse,
                                         OtpResponse otpResponse,
                                         AuthStatusDictionary authStatusDictionary,
                                         String accountLinkAttemptId) {

        authResponse.setStatusResponse(authStatusDictionary);
        authResponse.setAccountLinkAttemptId(accountLinkAttemptId);

        if (otpResponse != null) {
            authResponse.setOtpGenerationTime(otpResponse.getOtpGenerationTime());
            authResponse.setOtpExpirationTime(otpResponse.getOtpExpirationTime());
            authResponse.setOtp(otpResponse.getOtp());
            authResponse.setLoginSessionId(otpResponse.getLoginSessionId());
        } else {
            // explicitly clear OTP-related fields
            authResponse.setOtpGenerationTime(null);
            authResponse.setOtpExpirationTime(null);
            authResponse.setOtp(null);
            authResponse.setLoginSessionId(null);
        }
    }



    private DriverLoginRecord buildDriverLoginRecordBySocialLogin(SocialAuthLoginRequest request, String socialUId, String validatedProvider) {
        Instant now = Instant.now();
        return DriverLoginRecord.builder()
                .identifierType(validatedProvider)
                .identifier(socialUId)
                .loginSessionId(request.getDeviceId())
                .eventTimestamp(now)
                .eventType("SOCIAL_AUTH_VERIFIED")
                .firstLoginAt(now)
                .mobileVerified(false)
                .mobileVerificationAt(null)
                .build();
    }


    /**
     * Validates that the sign-in provider in the token exists in the DB.
     *
     * @param token Firebase token containing sign-in provider info
     * @return The validated provider name from Firebase
     * @throws AuthenticationException if the provider isn't found in DB
     */
    private String validateSignInProvider(FirebaseToken token) throws AuthenticationException {

        Map<String, Object> firebaseClaims = getFirebaseClaims(token);
        String signInProvider = (String) firebaseClaims.get(SIGN_IN_PROVIDER);
        log.debug("Extracted signInProvider from Firebase claims: {}", signInProvider);

        if (signInProvider == null) {
            throw new AuthenticationException(
                    AuthStatusDictionary.PROVIDER_NOT_FOUND.getMessage(),
                    AuthStatusDictionary.PROVIDER_NOT_FOUND.getStatusCode()
            );
        }

        // Fetch all provider names from DB
        List<String> allowedProviders = socialLoginAuthProviderService.getAllProviderNames();
        log.debug("Allowed sign-in providers from DB: {}", allowedProviders);

        // Compare case-insensitively against all DB provider names
        boolean exists = allowedProviders.stream()
                .anyMatch(p -> p.equalsIgnoreCase(signInProvider));

        if (!exists) {
            throw new AuthenticationException(
                    AuthStatusDictionary.PROVIDER_NOT_FOUND.getMessage(),
                    AuthStatusDictionary.PROVIDER_NOT_FOUND.getStatusCode()
            );
        }

        return signInProvider; // Return the validated provider name
    }


    /**
     * Refreshes access token using valid refresh token.
     * Rotates refresh token for enhanced security.
     *
     * @param request refresh token request
     * @return new access and refresh tokens
     * @throws TokenException if refresh token is invalid or expired
     */
    @Override
    public RefreshTokenResponse refreshToken(RefreshTokenRequest request) throws TokenException {
        // Rotate and get a new access and refresh token
        return refreshTokenService.refreshAccessToken(request.getRefreshToken());
    }

    @Override
    public void logout() throws SessionConflictException, AuthenticationException {
        // 1️⃣ Extract session info from SecurityContext
        SessionInfo session = securityUtils.getRequiredSession();

        String driverId = session.subjectId();
        String sessionId = session.sessionId();
        String jwtId = session.jwtId();
        Date tokenExpiry = securityUtils.getCurrentTokenExpiration();
        String logoutReason = "DRIVER_LOGOUT";

        // 2️⃣ Invalidate existing session keys in Redis
        sessionService.invalidateExistingSession(driverId, logoutReason);

        // 3️⃣ Revoke refresh token (delete Redis hash)
        refreshTokenService.revokeRefreshToken(driverId, sessionId);

        // 4️⃣ Blacklist current access token
        sessionService.blacklistAccessToken(jwtId, tokenExpiry);

        ClientInfo clientInfo = ClientInfoUtils.getClientInfo();

        String ipAddress = clientInfo.getIpAddress();
        String userAgent = clientInfo.getUserAgent();

        log.debug("Resolved IP={}, UA={}", ipAddress, userAgent);

        // 5️⃣ Log token blacklisting event
        auditService.auditTokenAsync(securityUtils.getCurrentAccessToken(), AuditEventType.TOKEN_BLACKLISTED, TokenType.ACCESS, ipAddress, userAgent);

        // Logout complete
        log.info("Driver {} successfully logged out and access token blacklisted (session {}).", driverId, sessionId);
    }

    @Override
    @Transactional
    public AuthenticationResponse silentLogin(String sessionId, String deviceId)
            throws AuthenticationException {

        try {
            // 1️⃣ Retrieve subjectId from Redis (reverse mapping)
            String subjectId = getSubjectIdFromRedis(sessionId);

            // 2️⃣ Retrieve session hash
            Map<Object, Object> sessionData = getSessionData(subjectId);

            String storedSessionId = getValueFromSession(sessionData, "sessionId", true);
            String storedDeviceId  = getValueFromSession(sessionData, "deviceId", true);
            int tokenVersion       = parseTokenVersion(getValueFromSession(sessionData, "tokenVersion", false));

            // 3️⃣ Validate session integrity
            validateSession(sessionId, storedSessionId, deviceId, storedDeviceId);

            // 4️⃣ Fetch driver details safely using Optional
            Optional<DriverDTO> driverOpt = driverService.findByDriverId(subjectId);

            if (driverOpt.isEmpty()) {
                throw new DriverException(
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                );
            }

            DriverDTO driver = driverOpt.get();

            // 5️⃣ Generate authentication response
            AuthenticationResponse authResponse = generateAuthenticationResponse(deviceId, driver, sessionId, tokenVersion);

            // 6️⃣ Store refresh token and audit tokens
            refreshTokenService.storeRefreshTokenHash(subjectId, authResponse.getRefreshToken());

            ClientInfo clientInfo = ClientInfoUtils.getClientInfo();

            String ipAddress = clientInfo.getIpAddress();
            String userAgent = clientInfo.getUserAgent();

            log.debug("Resolved IP={}, UA={}", ipAddress, userAgent);

            auditTokens(authResponse.getAccessToken(), authResponse.getRefreshToken(), AuditEventType.TOKEN_REFRESHED, ipAddress, userAgent);

            // 7️⃣ Refresh session TTL in Redis
            refreshSessionTTL(subjectId, sessionId);

            log.info("Silent login successful for driver {} with session {}", subjectId, storedSessionId);

            // 8️⃣ Return authentication response
            return authResponse;

        } catch (SessionConflictException | TokenException e) {
            throw new AuthenticationException(e.getMessage(), e.getErrorCode());

        } catch (DriverException | ConfigurationException e) {
            log.warn("Silent login failed: {}", e.getMessage());
            throw new AuthenticationException(AuthStatusDictionary.SILENT_LOGIN_FAILED.getMessage(), AuthStatusDictionary.SILENT_LOGIN_FAILED.getMessage());

        }
    }




// ---------------------- Helper Functions ----------------------

    private String getSubjectIdFromRedis(String sessionId) throws SessionConflictException {
        String sessionKey = "session:id:" + sessionId;
        String subjectId = redisTemplate.opsForValue().get(sessionKey);
        if (subjectId == null) {
            throw new SessionConflictException(AuthStatusDictionary.SESSION_EXPIRED.getMessage(),
                    AuthStatusDictionary.SESSION_EXPIRED.getStatusCode());
        }
        return subjectId;
    }

    private Map<Object, Object> getSessionData(String subjectId) throws SessionConflictException {
        String sessionHashKey = DRIVER_KEY_PREFIX + ":" + subjectId + ":session";

        Map<Object, Object> sessionData = redisTemplate.opsForHash().entries(sessionHashKey);
        if (sessionData.isEmpty()) {
            throw new SessionConflictException(AuthStatusDictionary.SESSION_EXPIRED.getMessage(),
                    AuthStatusDictionary.SESSION_EXPIRED.getStatusCode());
        }
        return sessionData;
    }

    private String getValueFromSession(Map<Object, Object> sessionData, String key, boolean mandatory) throws SessionConflictException {
        Object value = sessionData.get(key);
        if (mandatory && value == null) {
            throw new SessionConflictException(AuthStatusDictionary.SESSION_EXPIRED.getMessage(),
                    AuthStatusDictionary.SESSION_EXPIRED.getStatusCode());
        }
        return value != null ? value.toString() : null;
    }

    private int parseTokenVersion(String tokenVersionStr) {
        try {
            return tokenVersionStr != null ? Integer.parseInt(tokenVersionStr) : 1;
        } catch (NumberFormatException e) {
            log.warn("Invalid tokenVersion in Redis → {}. Defaulting to 1", tokenVersionStr);
            return 1;
        }
    }

    private void validateSession(String sessionId, String storedSessionId, String deviceId, String storedDeviceId)
            throws SessionConflictException {

        if (!sessionId.equals(storedSessionId)) {
            throw new SessionConflictException(AuthStatusDictionary.SESSION_EXPIRED.getMessage(),
                    AuthStatusDictionary.SESSION_EXPIRED.getStatusCode());
        }

        if (!deviceId.equals(storedDeviceId)) {
            throw new SessionConflictException(AuthStatusDictionary.SESSION_CONFLICT.getMessage(),
                    AuthStatusDictionary.SESSION_CONFLICT.getStatusCode());
        }
    }

    private void auditTokens(String accessToken, String refreshToken, AuditEventType auditEventType, String ipAddress, String userAgent) {

        auditService.auditTokenAsync(accessToken, auditEventType, TokenType.ACCESS, ipAddress, userAgent);
        auditService.auditTokenAsync(refreshToken, auditEventType, TokenType.REFRESH, ipAddress, userAgent);
    }

    private void refreshSessionTTL(String subjectId, String sessionId) {
        long ttlMillis = tokenProperties.getSessionExpiration();
        String sessionHashKey = DRIVER_KEY_PREFIX + ":" + subjectId + ":session";

        String sessionValueKey = "session:id:" + sessionId;

        redisTemplate.expire(sessionHashKey, Duration.ofMillis(ttlMillis));
        redisTemplate.expire(sessionValueKey, Duration.ofMillis(ttlMillis));
    }


    /**
     * ───────────────────────────────────────────────────────────────────────────────
     * Helper Methods
     * ───────────────────────────────────────────────────────────────────────────────
     */

    // ------------------------------------------------------------------------
    // OTP generation Methods
    // ------------------------------------------------------------------------
    private OtpResponse generateAndStoreNewOtp(OtpSecrets secrets, String loginSessionId) throws ConfigurationException, OtpGenerationException {
        Instant generationTime = Instant.now();
        long serverTime = generationTime.getEpochSecond();

        String generatedOtp = generateOtpForSecrets(secrets.getHashedIdentifierSecret(),
                secrets.getHashedDeviceSecret(),
                serverTime,
                secrets.getIdentifier());

        long expiration = otpProperties.getTime().getOtpExpiration();

        otpUtils.storeOtp(secrets.getHashedIdentifierSecret(),
                secrets.getHashedDeviceSecret(),
                generatedOtp, expiration);

        return buildOtpResponse(generationTime, expiration, generatedOtp, loginSessionId);
    }

    /**
     * Generates a combined OTP for both identifier and device secrets
     */
    private String generateOtpForSecrets(
            String hashedMobileSecret,
            String hashedDeviceSecret,
            long serverCurrentTime,
            String mobileNumber) throws ConfigurationException {

        // Generate OTP for identifier secret
        String mobileOtp = otpUtils.generateOtp(hashedMobileSecret, serverCurrentTime, otpProperties.getHashing().getIdentifier());

        // Generate OTP for device secret
        String deviceOtp = otpUtils.generateOtp(hashedDeviceSecret, serverCurrentTime, otpProperties.getHashing().getDevice());

        // Combine identifier and device OTPs into a final OTP
        String combinedOtp = otpUtils.combineOtp(deviceOtp, mobileOtp, otpProperties.getOtpDigit());

        if (combinedOtp.charAt(0) == DIGIT_ZERO) {
            // Generate a single random non-zero otpDigit (1–9)
            char randomDigit = (char) (DIGIT_ONE + ThreadLocalRandom.current().nextInt(DIGIT_NINE));

            // Replace the first character with the random otpDigit
            combinedOtp = randomDigit + combinedOtp.substring(1);
        }

        // Log the OTP generation
        log.debug("Successfully generated OTP for identifier: {}", maskingUtils.maskMobileNumber(mobileNumber));

        return combinedOtp;
    }


    /**
     * Builds an {@link OtpResponse} object containing OTP details, including generation time,
     * otpExpiration time, and session information.
     *
     * @param generationTime  the time the OTP was generated
     * @param expiryInSeconds the OTP validity duration in seconds
     * @param otp             the one-time password
     * @param loginSessionId  the associated login session ID
     * @return a populated {@link OtpResponse} object
     */
    private OtpResponse buildOtpResponse(Instant generationTime,
                                         long expiryInSeconds,
                                         String otp,
                                         String loginSessionId) {
        Instant expirationTime = generationTime.plusSeconds(expiryInSeconds);

        return OtpResponse.builder()
                .otpGenerationTime(DateTimeUtils.convertToIsoTimestamp(generationTime))
                .otpExpirationTime(DateTimeUtils.convertToIsoTimestamp(expirationTime))
                .otp(otp)
                .loginSessionId(loginSessionId)
                .build();
    }

    private OtpSecrets createOtpSecrets(String identifier, String deviceId) throws ConfigurationException {
        return OtpSecrets.builder()
                .hashedIdentifierSecret(
                        generateHashedSecret(
                                identifier,
                                otpProperties.getSharedSecret().getIdentifier()
                        )
                )
                .hashedDeviceSecret(
                        generateHashedSecret(
                                deviceId,
                                otpProperties.getSharedSecret().getDevice()
                        )
                )
                .identifier(identifier)
                .deviceId(deviceId)
                .build();
    }

    private OtpVerificationDTO createOtpVerificationParams(MobileOtpVerificationRequest request)
            throws ConfigurationException {

        String driverHash = generateHashedSecret(
                request.getMobileNumber(),
                otpProperties.getSharedSecret().getIdentifier()
        );
        String deviceHash = generateHashedSecret(
                request.getDeviceId(),
                otpProperties.getSharedSecret().getDevice()
        );

        return OtpVerificationDTO.builder()
                .driverIdentifierHash(driverHash)
                .deviceIdentifierHash(deviceHash)
                .otp(request.getOtp())
                .build();
    }

    private OtpVerificationDTO createOtpVerificationParamsForAddMobile(AddMobileOtpVerificationRequest request,
                                                                       String mobileNumber, String deviceId) throws ConfigurationException {

        String driverHash = generateHashedSecret(
                mobileNumber,
                otpProperties.getSharedSecret().getIdentifier()
        );
        String deviceHash = generateHashedSecret(
                deviceId,
                otpProperties.getSharedSecret().getDevice()
        );

        return OtpVerificationDTO.builder()
                .driverIdentifierHash(driverHash)
                .deviceIdentifierHash(deviceHash)
                .otp(request.getOtp())
                .build();
    }

    private OtpVerificationDTO createOtpVerificationParamsForEmail(EmailOtpVerificationRequest request)
            throws ConfigurationException {

        String driverHash = generateHashedSecret(
                request.getEmail().trim().toLowerCase(),
                otpProperties.getSharedSecret().getIdentifier()
        );
        String deviceHash = generateHashedSecret(
                request.getDeviceId(),
                otpProperties.getSharedSecret().getDevice()
        );

        return OtpVerificationDTO.builder()
                .driverIdentifierHash(driverHash)
                .deviceIdentifierHash(deviceHash)
                .otp(request.getOtp())
                .build();
    }


    // ------------------------------------------------------------------------
    // Firebase Token & Provider Validation Methods
    // ------------------------------------------------------------------------

    /**
     * Verifies the Firebase ID token
     */
    private FirebaseToken verifyFirebaseIdToken(String idToken) throws FirebaseAuthException {
        return FirebaseAuth.getInstance().verifyIdToken(idToken);
    }

    /**
     * Extracts Firebase claims from the token
     */
    private Map<String, Object> getFirebaseClaims(FirebaseToken token) throws AuthenticationException {
        Object firebaseObj = token.getClaims().get(FIREBASE);
        if (firebaseObj == null) {
            throw new AuthenticationException(
                    AuthStatusDictionary.FIREBASE_CLAIM_MISSING.getMessage(),
                    AuthStatusDictionary.FIREBASE_CLAIM_MISSING.getStatusCode()
            );
        }

        if (!(firebaseObj instanceof Map)) {
            throw new AuthenticationException(
                    AuthStatusDictionary.FIREBASE_CLAIM_INVALID.getMessage(),
                    AuthStatusDictionary.FIREBASE_CLAIM_INVALID.getStatusCode()
            );
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> claims = (Map<String, Object>) firebaseObj;
        return claims;
    }

    /**
     * Extracts the provider-specific driver ID from the token
     */
    private String extractProviderUid(FirebaseToken token, String provider) throws AuthenticationException {
        Map<String, Object> firebaseClaims = getFirebaseClaims(token);

        @SuppressWarnings("unchecked")
        Map<String, Object> identities = (Map<String, Object>) firebaseClaims.get(IDENTITIES);

        if (identities == null || identities.isEmpty()) {
            throw new AuthenticationException(
                    AuthStatusDictionary.IDENTITIES_NOT_FOUND.getMessage(),
                    AuthStatusDictionary.IDENTITIES_NOT_FOUND.getStatusCode()
            );
        }

        @SuppressWarnings("unchecked")
        List<String> providerUids = (List<String>) identities.get(provider.toLowerCase());

        if (providerUids == null || providerUids.isEmpty()) {
            throw new AuthenticationException(
                    AuthStatusDictionary.PROVIDER_UID_MISSING.getMessage(),
                    AuthStatusDictionary.PROVIDER_UID_MISSING.getStatusCode()
            );

        }

        return providerUids.getFirst();
    }

    private void validateOtpGenerationAllowed(OtpSecrets secrets) throws OtpGenerationException {
        otpUtils.validateOtpGenerationAllowed(
                secrets.getHashedIdentifierSecret(),
                secrets.getHashedDeviceSecret(),
                MIN_INTERVAL_OTP_REQUEST
        );
    }


    // ------------------------------------------------------------------------
    // Driver Registration Methods
    // ------------------------------------------------------------------------

    /**
     * Finds an existing driver by mobile number or registers a new one if not found.
     *
     * @param mobileNumber the mobile number to search or register
     * @return the {@link DriverDTO} for the existing or newly created driver
     * @throws DriverException if registration fails
     */
    private DriverDTO findOrRegisterDriver(String mobileNumber, Optional<DriverDTO> driverOpt) throws DriverException {


        if (driverOpt.isPresent()) {
            DriverDTO existingDriver = driverOpt.get();
            log.info("Existing driver found with ID: {}", existingDriver.getDriverId());
            DriverAccountStatusResponse driverStatusById = driverService.getDriverStatusById(existingDriver.getDriverId());

            if (DriverAccountStatus.REQUESTED_FOR_DELETION.equals(driverStatusById.getAccountStatus())){
                driverService.updatedDriverForReLogin(existingDriver.getDriverId());
                driverStatusById = driverService.getDriverStatusById(existingDriver.getDriverId());
            }
            existingDriver.setAccountStatus(driverStatusById.getAccountStatus());
            existingDriver.setProfilePictureUrl(driverStatusById.getProfilePictureUrl());
            return existingDriver;
        }

        String maskedMobile = maskingUtils.maskMobileNumber(mobileNumber);
        log.info("No existing driver found. Registering new driver with mobile: {}", maskedMobile);
        DriverDTO newDriver = driverService.createDriverByMobileNumber(mobileNumber);
        log.info("Successfully registered driver with ID: {}", newDriver.getDriverId());
        // 🚀 Call fleet creation asynchronously
        createFleetAsync(newDriver.getDriverId(), newDriver.getMobileNumber());
        return newDriver;
    }


    // ------------------------------------------------------------------------
    // Token Generation & Authentication Methods
    // ------------------------------------------------------------------------


    private AuthenticationResponse generateAuthenticationResponse(
            String deviceId,
            DriverDTO driver,
            String sessionId,
            int tokenVersion
    ) throws TokenException {

        // 1️⃣ Load driver authorities
        List<String> authorities = AuthoritiesUtil.getAuthorities(UserType.DRIVER.name());

        // 2️⃣ Generate access token
        String accessToken = jwtTokenProvider.createAccessToken(
                driver.getDriverId(),
                UserType.DRIVER.name(),
                authorities,
                deviceId,
                sessionId,
                tokenVersion
        );

        // 3️⃣ Generate refresh token
        String refreshToken = jwtTokenProvider.createRefreshToken(
                driver.getDriverId(),
                UserType.DRIVER.name(),
                sessionId,
                tokenVersion,
                deviceId
        );

        // 4️⃣ Build response
        return AuthenticationResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .driver(driver)
                .sessionId(sessionId)
                .build();
    }


    private AuthenticationResponse generateAuthenticationResponseWithResponseStatus(String deviceId, DriverDTO driver,
                                                                                    AuthStatusDictionary responseStatus, String sessionId,
                                                                                    int tokenVersion) throws TokenException {
        try {
            // Get authorities for the driver
            List<String> authorities = getAuthorities(UserType.DRIVER.name());

            // 2️⃣ Generate access token
            String accessToken = jwtTokenProvider.createAccessToken(
                    driver.getDriverId(),
                    UserType.DRIVER.name(),
                    authorities,
                    deviceId,
                    sessionId,
                    tokenVersion
            );

            // 3️⃣ Generate refresh token
            String refreshToken = jwtTokenProvider.createRefreshToken(
                    driver.getDriverId(),
                    sessionId,
                    UserType.DRIVER.name(),
                    tokenVersion,
                    deviceId
            );
            Boolean registrationCompleted = (Objects.nonNull(driver.getAccountStatus()) && driver.getAccountStatus().equals(DriverAccountStatus.REGISTRATION_COMPLETED));
            AuthStatusDictionary status = Boolean.TRUE.equals(registrationCompleted)
                    ? AuthStatusDictionary.AUTHENTICATION_SUCCESS
                    : responseStatus;

            return AuthenticationResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .driver(driver)
                    .status(status)
                    .sessionId(sessionId)
                    .build();
        } catch (Exception e) {
            log.warn("Error generating authentication tokens: {}", e.getMessage());
            throw new TokenException(
                    AuthStatusDictionary.TOKEN_GENERATION_FAILED.getMessage(),
                    AuthStatusDictionary.TOKEN_GENERATION_FAILED.getStatusCode()
            );
        }
    }


    private AuthenticationResponse generateAuthenticationResponseWithResponse(String deviceId, PendingRegistration pendingRegistration, AuthStatusDictionary status) throws
            TokenException {
        try {

            // Create tokens
            String accessToken = jwtTokenProvider.createPendingRegistrationToken(
                    pendingRegistration.getPid(),
                    UserType.DRIVER_ON_PENDING_REGISTRATION.name(),
                    deviceId
            );

            return AuthenticationResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(null)
                    .driver(null)
                    .status(status)
                    .build();
        } catch (Exception e) {
            log.warn("Error generating authentication tokens: {}", e.getMessage());
            throw new TokenException(
                    AuthStatusDictionary.TOKEN_GENERATION_FAILED.getMessage(),
                    AuthStatusDictionary.TOKEN_GENERATION_FAILED.getStatusCode()
            );
        }
    }

    /**
     * Get a list of authorities for the given user type
     *
     * @param userType The user type (e.g., "DRIVER", "USER", "ADMIN")
     * @return List of authority strings with ROLE_ prefix
     */
    private List<String> getAuthorities(String userType) {
        List<String> authorities = new ArrayList<>();

        // Add the role based on user type with ROLE_ prefix
        if (userType != null) {
            authorities.add(AuthorityConstants.ROLE_DRIVER);
        }

        // You can add more common authorities here if needed

        return authorities;
    }


    // ------------------------------------------------------------------------
    // Security Utility Methods
    // ------------------------------------------------------------------------

    /**
     * Generates a hashed secret using input and shared secret
     */
    private String generateHashedSecret(String input, String secretPart) throws ConfigurationException {
        String secretBase = buildSecretBase(input, secretPart);
        String algorithm = otpProperties.getHashing().getSecret();
        return hashingUtils.hashSecretBase(secretBase, algorithm);
    }

    /**
     * Combines input and secret part to form a string for hashing
     */
    private String buildSecretBase(String input, String secretPart) {
        return String.format("%s%s", input, secretPart);
    }
}