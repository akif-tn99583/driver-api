package com.technonext.ridesharing.driverservice.constant.statusdictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Diver-related status codes & messages.
 */
@Getter
@RequiredArgsConstructor
public enum DriverStatusDictionary {

    // Success code & messages
    GET_PROFILE_DATA_SUCCESS(                   "101-004-0001-0", "Driver profile retrieved successfully"),
    ACCOUNT_STATUS(                             "101-004-0002-0", "Account status fetched successfully"),
    DRIVER_SOCIAL_ACCOUNT_CONNECT_SUCCESS(      "101-004-0003-0", "Driver social account connect successfully"),
    DRIVER_SOCIAL_ACCOUNT_DISCONNECT_SUCCESS(   "101-004-0004-0", "Driver social account disconnect successfully"),
    DRIVER_LIST_FILTER_SUCCESS(                 "100-004-0005-0", "Driver list filtered successfully"),
    ACCOUNT_DELETION_REQUESTED(                 "101-004-0006-0", "Account deletion requested successfully"),
    DELETION_REASONS_RETRIEVED(                 "101-004-0007-0", "Deletion reason questions retrieved successfully"),
    DELETION_CONDITIONS_CHECKED(                "101-004-0008-0", "Deletion conditions checked successfully"),

    // Error code & messages
    MOBILE_ALREADY_EXISTS(                      "101-004-4001-1", "Driver already exists with mobile number"),
    EMAIL_ALREADY_EXISTS(                       "101-004-4002-1", "Driver already exists with email"),
    SOCIAL_ID_ALREADY_EXISTS(                   "101-004-4003-1", "Driver already exists with social ID" ),
    DRIVER_NOT_FOUND(                           "101-004-4004-1", "Driver with the given ID does not exist"),
    FILE_NOT_FOUND(                             "101-004-4005-1", "File is not found"),
    DRIVER_SOCIAL_ACCOUNT_ALREADY_EXIST(        "101-004-4006-1", "Social account already exists"),
    SOCIAL_AUTH_PROVIDER_NOT_FOUND(             "101-004-4007-1", "Auth provider is not found"),
    IDENTITIES_NOT_FOUND(                       "101-004-4008-1", "Identities not found"),
    PROVIDER_UID_MISSING(                       "101-004-4009-1", "Provider UID is missing"),
    FIREBASE_AUTHENTICATION_EXCEPTION(          "101-004-4010-1", "Something went wrong. Please try again"),
    SOCIAL_AUTH_PROVIDER_MISMATCH(              "101-004-4011-1", "Social auth provider mismatch"),
    DRIVER_SOCIAL_APP_NOT_FOUND(                "101-004-4012-1", "Driver social account is not found"),
    ONGOING_RIDES_NOT_COMPLETE(                 "101-004-4013-1", "Cannot delete account. All ongoing rides must be completed first"),
    SCHEDULED_RIDES_NOT_CANCELLED(              "101-004-4014-1", "Cannot delete account. All scheduled rides must be cancelled first"),
    INVALID_OTP(                                "101-004-4015-1", "Invalid OTP. Please verify the OTP code and try again"),
    INTERNAL_SERVER_ERROR(                      "101-004-4016-1", "An internal server error occurred"),
    UPDATED_FAILED_ACCOUNT_STATUS_FOR_RE_LOGIN("101-004-4017-1", "Updated failed to account status for re-login"),;


    private final String statusCode;
    private final String message;
}