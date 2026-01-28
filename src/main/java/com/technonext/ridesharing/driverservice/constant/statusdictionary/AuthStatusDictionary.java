package com.technonext.ridesharing.driverservice.constant.statusdictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Authentication related status codes & messages.
 */
@Getter
@RequiredArgsConstructor
public enum AuthStatusDictionary {

    // Success code & messages
    OTP_SENT_SUCCESS(                                   "101-001-0001-0", "OTP has been sent successfully"),  // send-otp
    AUTHENTICATION_SUCCESS(                             "101-001-0002-0", "Driver authenticated successfully"), // verify-otp
    MOBILE_OTP_VERIFIED_AND_REQUIRED_REGISTRATION(      "101-001-0003-0", "Mobile otp successfully verified and required to complete registration"),  // verify-otp
    SOCIAL_LOGIN_SUCCESS_AND_REQUIRED_MOBILE_NUMBER(    "101-001-0004-0", "Logged in via social ID. Mobile number is required"),  // login-social
    SENT_MOBILE_OTP(                                    "101-001-0005-0", "OTP has been sent to the mobile number"),
    WANT_TO_LINK_MOBILE_NUMBER(                         "101-001-0006-0", "Driver exists. Do you want to link this mobile number?"),
    NUMBER_NOT_ALLOWED(                                 "101-001-0007-0", "This mobile number is not allowed"),
    AUTHENTICATION_SUCCESS_REQUIRED_REGISTRATION(       "101-001-0008-0", "Driver authenticated successfully. Required to complete registration"),
    TOKEN_REFRESH_SUCCESS(                              "101-001-0009-0", "Refresh token successful"),
    EMAIL_OTP_VERIFIED_AND_REQUIRED_MOBILE_NUMBER(      "101-001-0010-0", "Email otp successfully verified and required mobile number"),  // verify-otp
    LOGOUT_SUCCESS(                                     "100-001-0011-0", "Driver logged out successfully"),
    SILENT_LOGIN_SUCCESS(                               "100-001-0012-0", "Silent login successful"),

    // Error codes & messages
    ALGORITHM_NOT_FOUND(                                "101-001-1001-1", "Algorithm not found"),
    INVALID_SECRET_KEY(                                 "101-001-1002-1", "Secret key cannot be null or empty"),
    OTP_REQUEST_TOO_FREQUENT(                           "101-001-1003-1", "OTP was sent recently. Please wait before requesting again"),

    TOO_MANY_INCORRECT_ATTEMPTS(                        "101-001-1004-1", "Too many incorrect OTP attempts. Please try again later"),
    INVALID_OTP(                                        "101-001-1005-1", "Invalid OTP. Please try again"),
    EXPIRED_OTP(                                        "101-001-1006-1", "Expired OTP. Please try again"),

    ACCOUNT_LINK_ATTEMPT_NOT_FOUND(                     "101-001-1007-1", "Account link attempt with the given ID does not exist"),

    PROVIDER_NOT_FOUND(                                 "101-001-1008-1", "Social Login Provider is not found"),
    FIREBASE_CLAIM_MISSING(                             "101-001-1009-1", "Firebase claim is missing"),
    FIREBASE_CLAIM_INVALID(                             "101-001-1010-1", "Firebase claim is invalid"),
    IDENTITIES_NOT_FOUND(                               "101-001-1011-1", "Identities not found"),
    PROVIDER_UID_MISSING(                               "101-001-1012-1", "Provider UID is missing"),

    INVALID_HASHED_SECRET(                              "101-001-1013-1", "Hashed secret is invalid"),
    INVALID_OTP_LENGTH(                                 "101-001-1014-1", "Invalid otp length"),

    TOKEN_GENERATION_FAILED(                            "101-001-1015-1", "Failed to generate authentication token"),
    SOCIAL_AUTH_EXCEPTION(                              "101-001-1016-1", "Social login failed"),

    FLEET_CREATION_FAILED(                              "101-001-1017-1", "Failed to create fleet for driver"),
    AUTHENTICATION_FAILED(                              "101-001-1018-1", "Authentication failed. Please try again"),
    CONFIGURATION_ERROR(                                "101-001-1019-1", "Configuration error"),

    ACCESS_TOKEN_EXPIRED(         "401-001-4001-1", "Access token has expired"),
    MISSING_TOKEN(                "401-001-4002-1", "Access token is missing"),
    TOKEN_BLACKLISTED(            "401-001-4003-1", "Access Token has been revoked or blacklisted"),
    INVALID_TOKEN(                "401-001-4004-1", "Access Token is invalid or malformed"),
    REFRESH_TOKEN_EXPIRED(        "401-002-4001-1", "Refresh token has expired"),
    REFRESH_REUSED(               "401-002-4002-1", "Refresh token has been reused or compromised"),
    INVALID_TOKEN_TYPE(           "401-002-4003-1", "Token type is invalid"),
    SESSION_EXPIRED(              "401-003-4001-1", "Session has expired or does not exist. Please log in again"),
    SESSION_INVALID(              "401-003-4002-1", "Session is no longer valid or has been replaced"),
    SESSION_CONFLICT(             "401-003-4003-1", "This session has been terminated due to a login from another device"),
    SILENT_LOGIN_FAILED(          "401-003-4004-1", "Silent login failed");

    private final String statusCode;
    private final String message;
}