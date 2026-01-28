package com.technonext.ridesharing.driverservice.constant.statusdictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Divers verification related status codes & messages.
 */
@Getter
@RequiredArgsConstructor
public enum DriverVerificationStatusDictionary {

    // Success code & messages
    DRIVER_IDENTITY_SUCCESS(                    "101-005-0001-0", "Driver identity data retrieved successfully"),
    DRIVER_LICENSE_SUCCESS(                     "101-005-0002-0", "Driver license data retrieved successfully"),
    DRIVER_ADD_IDENTITY_SUCCESS(                "101-005-0003-0", "Driver additional info retrieved successfully"),

    DRIVER_IDENTITY_VERIFICATION_SUCCESS(       "101-005-0004-0", "Driver identity documents verification updated successfully"),
    DRIVER_LICENSE_VERIFICATION_SUCCESS(        "101-005-0005-0", "Driver license verification updated successfully"),
    DRIVER_ADD_IDENTITY_VERIFICATION_SUCCESS(   "101-005-0006-0", "Driver additional identity verification updated successfully"),
    DRIVER_FINAL_VERIFICATION_SUCCESS(          "101-005-0007-0", "Driver final verification completed successfully"),
    QUESTIONNAIRE_FETCH_SUCCESS(                "101-005-0008-0", "Driver verification questionnaire fetched successfully"),

    // Error code & messages
    IDENTITIES_NOT_FOUND(                       "101-005-5001-1", "Identities not found"),
    DRIVER_LICENSE_NOT_EXIST(                   "101-005-5002-1", "Driver license not found"),
    ADDITIONAL_IDENTITY_NOT_FOUND(              "101-005-5003-1", "Additional Identities not found"),

    ONLY_LATEST_VERSION_CAN_BE_VERIFIED(        "101-005-5004-1", "Only latest version can be verified"),
    LOCK_ACQUIRED(                              "101-005-5005-1", "Driver's documents are currently being viewed by another admin"),
    ALL_DOCS_MUST_BE_VERIFIED(                  "101-005-5006-1", "Driver's identity, license, and additional information must be verified before final approval"),

    DRIVER_LICENSE_UPDATE_FAILED(               "101-005-5007-1", "Failed to update driver license"),

    QUESTIONNAIRE_FETCH_FAILED(                 "101-005-5008-1", "Failed to fetch driver verification questionnaire"),
    QUESTIONNAIRE_NOT_FOUND(                    "101-005-5009-1", "No questionnaire data found");

    private final String statusCode;
    private final String message;
}