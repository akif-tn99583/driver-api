package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.exception.*;
import com.technonext.ridesharing.driverservice.model.dto.request.*;
import com.technonext.ridesharing.driverservice.model.dto.response.*;
import jakarta.validation.Valid;

public interface AuthService {
    /**
     * Login a driver with phone number and obtain OTP
     *
     * @param request The login request containing phone number and device ID
     * @return OTP response with generated OTP information
     */
    OtpResponse sendOtpToMobile(MobileLoginRequest request) throws AuthenticationException;

    /**
     * Verify OTP and authenticate the driver
     *
     * @param request The OTP verification request
     * @return Authentication response with tokens & registration status
     */
    AuthenticationResponse verifyMobileOtpAndAuthenticate(MobileOtpVerificationRequest request) throws AuthenticationException;

    /**
     * Verify OTP and authenticate the driver
     *
     * @param request The OTP verification request
     * @return Authentication response with tokens & registration status
     */
    AuthenticationResponse verifyEmailOtpAndAuthenticate(EmailOtpVerificationRequest request) throws AuthenticationException;

    /**
     * Refreshes the access token using the given refresh token request.
     *
     * @param request the refresh token request
     * @return the new access token response
     * @throws TokenException if the token is invalid or expired
     */
    RefreshTokenResponse refreshToken(RefreshTokenRequest request) throws TokenException;


    /**
     * Login a driver with email and obtain OTP
     *
     * @param request The login request containing email and device ID
     * @return OTP response with generated OTP information
     */
    OtpResponse sendOtpToEmail(@Valid EmailLoginRequest request) throws AuthenticationException;

    /**
     * Verifies a driver's social authentication login.
     *
     * @param request Request body for social login request
     * @return authentication response which includes JWT token for a driver
     * @throws AuthenticationException if authentication fails
     */
    AuthenticationResponse verifySocialAuthLogin(@Valid SocialAuthLoginRequest request) throws AuthenticationException;

    /**
     *
     * @param request Request contains mobile number that driver wants to link with his/ her account
     * @param token temporary token
     * @return response contains otp related info in case we are allowing them to add this mobile number
     * @throws AuthenticationException in case wrong token given
     */
    AuthenticationResponseForRequiredMobile addMobileNumber(@Valid RequiredMobileNoRequest request, String token) throws AuthenticationException;

    AuthenticationResponseForLinkedMobile wantToLinkMobileNumber(@Valid LinkedToMobileRequest request, String token) throws AuthenticationException;

    AuthenticationResponse addMobileVerifyOtpAndAuthenticate(@Valid AddMobileOtpVerificationRequest request, String token) throws AuthenticationException;
    /**
     * Logout user by invalidating the active session using data extracted from the JWT.
     */
    void logout() throws SessionConflictException, AuthenticationException;

    /**
     * Performs a silent login using the current session.
     * <p>
     * If the session is valid and not expired, this method generates a new access token,
     * a new refresh token, and rotates the session ID.
     *
     * @return AuthenticationResponse containing the new access token, refresh token, and session ID
     * @throws SessionConflictException if there is a conflicting active session
     */
    AuthenticationResponse silentLogin(String sessionId, String deviceId)
            throws AuthenticationException;

}