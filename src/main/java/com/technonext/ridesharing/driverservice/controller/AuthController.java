package com.technonext.ridesharing.driverservice.controller;

import com.technonext.ridesharing.driverservice.constant.ApiRoutes;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.AuthStatusDictionary;
import com.technonext.ridesharing.driverservice.model.dto.request.*;
import com.technonext.ridesharing.driverservice.model.dto.response.*;
import com.technonext.ridesharing.driverservice.model.enums.DriverAccountStatus;
import com.technonext.ridesharing.driverservice.exception.*;
import com.technonext.ridesharing.driverservice.model.dto.response.base.MetaData;
import com.technonext.ridesharing.driverservice.security.constants.AuthorityConstants;
import com.technonext.ridesharing.driverservice.security.jwt.JwtTokenProvider;
import com.technonext.ridesharing.driverservice.util.DateTimeUtils;
import com.technonext.ridesharing.driverservice.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import static com.technonext.ridesharing.driverservice.constant.ApiRoutes.*;

@RestController
@RequestMapping(API_VERSION_V1)
@Tag(name = "Driver Auth Management", description = "API endpoints to manage a driver's authentication")
@RequiredArgsConstructor
@Log4j2
public class AuthController {

    public static final String ENTITY_NAME = "AUTHENTICATION";
    private static final String TOKEN_PREFIX = "Bearer ";
    private final AuthService authService;

    private final JwtTokenProvider jwtTokenProvider;

    @Operation(
            summary = "Send OTP to Mobile",
            description = "Send OTP to mobile number while driver selects login via mobile",
            security = @SecurityRequirement(name = "")
    )
    @PostMapping(ApiRoutes.AuthController.MOBILE_SEND_OTP)
    public ResponseEntity<ApiResponse<OtpResponse>> sendOtpToMobile(@Valid @RequestBody MobileLoginRequest request) {
        try {
            OtpResponse response = authService.sendOtpToMobile(request);
            return ResponseEntity.ok(
                    ApiResponse.<OtpResponse>builder()
                            .status(AuthStatusDictionary.OTP_SENT_SUCCESS.getStatusCode())
                            .message(AuthStatusDictionary.OTP_SENT_SUCCESS.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (AuthenticationException e) {
            throw new BadRequestAlertException(
                    e.getMessage(), ENTITY_NAME, e.getErrorCode()
            );
        }
    }

    @Operation(
            summary = "Send OTP to Email",
            description = "Send OTP to email address while driver selects login via email",
            security = @SecurityRequirement(name = "")
    )
    @PostMapping(ApiRoutes.AuthController.EMAIL_SEND_OTP)
    public ResponseEntity<ApiResponse<OtpResponse>> sendOtpToEmail(@Valid @RequestBody EmailLoginRequest request) {
        try {
            OtpResponse response = authService.sendOtpToEmail(request);
            return ResponseEntity.ok(
                    ApiResponse.<OtpResponse>builder()
                            .status(AuthStatusDictionary.OTP_SENT_SUCCESS.getStatusCode())
                            .message(AuthStatusDictionary.OTP_SENT_SUCCESS.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (AuthenticationException e) {
            throw new BadRequestAlertException(
                    e.getMessage(), ENTITY_NAME, e.getErrorCode()
            );
        }
    }


    @Operation(
            summary = "Verify Mobile OTP",
            description = "Verify OTP sent to mobile and complete authentication",
            security = @SecurityRequirement(name = "")
    )
    @PostMapping(ApiRoutes.AuthController.MOBILE_VERIFY_OTP)
    public ResponseEntity<ApiResponse<AuthenticationResponse>> verifyMobileOtpAndAuthenticate(@Valid @RequestBody MobileOtpVerificationRequest request) {
        try {
            AuthenticationResponse response = authService.verifyMobileOtpAndAuthenticate(request);

            boolean registrationCompleted = response.getDriver().getAccountStatus().equals(DriverAccountStatus.REGISTRATION_COMPLETED);
            AuthStatusDictionary status = registrationCompleted
                    ? AuthStatusDictionary.AUTHENTICATION_SUCCESS
                    : AuthStatusDictionary.MOBILE_OTP_VERIFIED_AND_REQUIRED_REGISTRATION;

            return ResponseEntity.ok(
                    ApiResponse.<AuthenticationResponse>builder()
                            .status(status.getStatusCode())
                            .message(status.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (AuthenticationException e) {
            throw new BadRequestAlertException(
                    e.getMessage(), ENTITY_NAME, e.getErrorCode()
            );
        }
    }

    @Operation(
            summary = "Verify Email OTP",
            description = "Verify OTP sent to mobile and complete authentication",
            security = @SecurityRequirement(name = "")
    )
    @PostMapping(ApiRoutes.AuthController.EMAIL_VERIFY_OTP)
    public ResponseEntity<ApiResponse<AuthenticationResponse>> verifyEmailOtpAndAuthenticate(
            @Valid @RequestBody EmailOtpVerificationRequest request) {
        try {
            AuthenticationResponse response = authService.verifyEmailOtpAndAuthenticate(request);

            ApiResponse<AuthenticationResponse> apiResponse = ApiResponse.<AuthenticationResponse>builder()
                    .status(response.getStatus().getStatusCode())
                    .message(response.getStatus().getMessage())
                    .data(response)
                    .meta(MetaData.builder()
                            .timestamp(DateTimeUtils.getIsoTimestamp())
                            .build())
                    .build();

            return ResponseEntity.ok(apiResponse);

        } catch (AuthenticationException e) {
            throw new BadRequestAlertException(
                    e.getMessage(), ENTITY_NAME, e.getErrorCode()
            );
        }
    }



    @Operation(
            summary = "Driver social login",
            description = "Initiate social login process for driver and generate tokens",
            security = @SecurityRequirement(name = "")
    )
    @PostMapping(ApiRoutes.AuthController.SOCIAL_VERIFY)
    public ResponseEntity<ApiResponse<AuthenticationResponse>> verifySocialAuthLogin(@Valid @RequestBody SocialAuthLoginRequest request) {
        try {
            AuthenticationResponse response = authService.verifySocialAuthLogin(request);

            ApiResponse<AuthenticationResponse> apiResponse = ApiResponse.<AuthenticationResponse>builder()
                    .status(response.getStatus().getStatusCode())
                    .message(response.getStatus().getMessage())
                    .data(response)
                    .meta(MetaData.builder()
                            .timestamp(DateTimeUtils.getIsoTimestamp())
                            .build())
                    .build();

            return ResponseEntity.ok(apiResponse);
        } catch (AuthenticationException e) {
            throw new BadRequestAlertException(
                    e.getMessage(), ENTITY_NAME, e.getErrorCode()
            );
        }
    }

    @Operation(
        summary = "Required mobile number and full name",
        description = "Required mobile number and full name to save driver for login",
        security = @SecurityRequirement(name = "")
    )
    @PostMapping(ApiRoutes.AuthController.AUTH_ADD_MOBILE)
    public ResponseEntity<ApiResponse<AuthenticationResponseForRequiredMobile>> addMobileNumber(
        @Valid @RequestBody RequiredMobileNoRequest request,
        @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith(TOKEN_PREFIX)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            String token = authHeader.substring(7);

            if (!jwtTokenProvider.validateToken(token) || !jwtTokenProvider.isTemporaryToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            AuthenticationResponseForRequiredMobile response = authService.addMobileNumber(request, token);

            ApiResponse<AuthenticationResponseForRequiredMobile> apiResponse =
                ApiResponse.<AuthenticationResponseForRequiredMobile>builder()
                    .status(response.getStatusResponse().getStatusCode())
                    .message(response.getStatusResponse().getMessage())
                    .data(response)
                    .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                    .build();

            return ResponseEntity.ok(apiResponse);

        } catch (AuthenticationException e) {
            throw new BadRequestAlertException(
                e.getMessage(), ENTITY_NAME, e.getErrorCode()
            );
        }
    }

    @Operation(
            summary = "Want to link boolean and account link attempt id",
            description = "Want to link boolean and account link attempt id",
            security = @SecurityRequirement(name = "")
    )
    @PostMapping(ApiRoutes.AuthController.WANT_TO_LINK_MOBILE_NUMBER)
    public ResponseEntity<ApiResponse<AuthenticationResponseForLinkedMobile>> linkedMobileNumber(
            @Valid @RequestBody LinkedToMobileRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith(TOKEN_PREFIX)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            String token = authHeader.substring(7);

            if (!jwtTokenProvider.validateToken(token) || !jwtTokenProvider.isTemporaryToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            AuthenticationResponseForLinkedMobile response = authService.wantToLinkMobileNumber(request, token);

            ApiResponse<AuthenticationResponseForLinkedMobile> apiResponse =
                    ApiResponse.<AuthenticationResponseForLinkedMobile>builder()
                            .status(response.getStatusResponse().getStatusCode())
                            .message(response.getStatusResponse().getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build();

            return ResponseEntity.ok(apiResponse);
        } catch (AuthenticationException e) {
            throw new BadRequestAlertException(
                    e.getMessage(), ENTITY_NAME, e.getErrorCode()
            );
        }
    }

    @Operation(
            summary = "Verify Mobile OTP",
            description = "Verify OTP sent to mobile and complete authentication",
            security = @SecurityRequirement(name = "")
    )
    @PostMapping(ApiRoutes.AuthController.ADD_MOBILE_VERIFY_OTP)
    public ResponseEntity<ApiResponse<AuthenticationResponse>> addMobileVerifyOtpAndAuthenticate(
            @Valid @RequestBody AddMobileOtpVerificationRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith(TOKEN_PREFIX)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            String token = authHeader.substring(7);

            if (!jwtTokenProvider.validateToken(token) || !jwtTokenProvider.isTemporaryToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            AuthenticationResponse response = authService.addMobileVerifyOtpAndAuthenticate(request, token);

            boolean registrationCompleted = response.getDriver().getAccountStatus().equals(DriverAccountStatus.REGISTRATION_COMPLETED);

            AuthStatusDictionary status = registrationCompleted
                    ? AuthStatusDictionary.AUTHENTICATION_SUCCESS
                    : AuthStatusDictionary.MOBILE_OTP_VERIFIED_AND_REQUIRED_REGISTRATION;

            ApiResponse<AuthenticationResponse> apiResponse =
                    ApiResponse.<AuthenticationResponse>builder()
                            .status(status.getStatusCode())
                            .message(status.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build();

            return ResponseEntity.ok(apiResponse);
        } catch (AuthenticationException e) {
            throw new BadRequestAlertException(
                    e.getMessage(), ENTITY_NAME, e.getErrorCode()
            );
        }
    }


    @Operation(
            summary = "Refresh JWT using refresh token",
            description = "Refresh JWT access token using a valid refresh token",
            security = @SecurityRequirement(name = "")
    )
    @PostMapping(ApiRoutes.AuthController.REFRESH_TOKEN)
    public ResponseEntity<ApiResponse<RefreshTokenResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {
        try {
            RefreshTokenResponse response = authService.refreshToken(request);

            return ResponseEntity.ok(
                    ApiResponse.<RefreshTokenResponse>builder()
                            .status(AuthStatusDictionary.TOKEN_REFRESH_SUCCESS.getStatusCode())
                            .message(AuthStatusDictionary.TOKEN_REFRESH_SUCCESS.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (TokenException e) {
            // 401 Unauthorized with headers only
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .header("X-Auth-Error-Code", e.getErrorCode())
                    .header("X-Auth-Error-Message", e.getMessage())
                    .build();
        }
    }

    @Operation(
            summary = "Logout user",
            description = "Invalidate user session and logout using token data",
            security = @SecurityRequirement(name = "")
    )
    @PostMapping(ApiRoutes.AuthController.LOGOUT)
    @Secured({AuthorityConstants.ROLE_DRIVER})
    public ResponseEntity<ApiResponse<Void>> logout() {
        try {
            authService.logout(); // Extract data from JWT inside the service

            return ResponseEntity.ok(
                    ApiResponse.<Void>builder()
                            .status(AuthStatusDictionary.LOGOUT_SUCCESS.getStatusCode())
                            .message(AuthStatusDictionary.LOGOUT_SUCCESS.getMessage())
                            .data(null)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );

        } catch (SessionConflictException | AuthenticationException e) {
            throw new BadRequestAlertException(
                    e.getMessage(), ENTITY_NAME, e.getErrorCode()
            );
        }
    }

    @Operation(
            summary = "Silent Login",
            description = "Generate new access and refresh tokens using a valid session ID and device ID when refresh token has expired",
            security = @SecurityRequirement(name = "")
    )
    @PostMapping(ApiRoutes.AuthController.SILENT_LOGIN)
    public ResponseEntity<ApiResponse<AuthenticationResponse>> silentLogin(
            @RequestParam("sessionId") String sessionId,
            @RequestParam("deviceId") String deviceId
    ) {
        try {
            // Service handles session validation and token/session rotation
            AuthenticationResponse response = authService.silentLogin(sessionId, deviceId);

            return ResponseEntity.ok(
                    ApiResponse.<AuthenticationResponse>builder()
                            .status(AuthStatusDictionary.SILENT_LOGIN_SUCCESS.getStatusCode())
                            .message(AuthStatusDictionary.SILENT_LOGIN_SUCCESS.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );

        } catch (AuthenticationException e) {
            // 401 Unauthorized with headers only
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .header("X-Auth-Error-Code", e.getErrorCode())
                    .header("X-Auth-Error-Message", e.getMessage())
                    .build();
        }
    }

}


