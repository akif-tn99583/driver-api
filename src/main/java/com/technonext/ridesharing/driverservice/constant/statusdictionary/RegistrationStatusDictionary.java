package com.technonext.ridesharing.driverservice.constant.statusdictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Driver Registration related status codes and messages.
 */
@Getter
@RequiredArgsConstructor
public enum RegistrationStatusDictionary {

    // Success code and messages
    REGISTRATION_START_SUCCESS(                 "101-007-0001-0", "Registration started successfully"),
    PROFILE_PICTURE_UPLOAD_SUCCESS(             "101-007-0002-0", "Profile picture uploaded successfully"),

    LICENSE_DOCUMENT_SUBMITTED_SUCCESS(         "101-007-0003-0", "License info uploaded successfully"),
    IDENTITY_INFO_UPLOAD_SUCCESS(               "101-007-0004-0", "Identity info uploaded successfully"),
    ADDITIONAL_IDENTITY_INFO_UPLOAD_SUCCESS(    "101-007-0005-0", "Additional Identity info uploaded successfully"),

    STEP_UPDATED(                               "101-007-0006-0", "Step completion for driver updated successfully"),
    REGISTRATION_STEP_ALREADY_UPDATED(          "101-007-0007-0", "Registration step is already updated"),

    PAYMENT_METHOD_UPDATE_SUCCESS(              "101-007-0008-0", "Payment method updated successfully"),

    // Error code & messages
    REGISTRATION_EXISTS(                        "101-007-7001-1", "Registration for current driver exists"),
    INVALID_FILE_UPLOAD(                        "101-007-7002-1", "Could not store file. Please try again"),
    FILE_UPLOAD_FAILED(                         "101-007-7003-1", "File upload failed"),
    PROFILE_PICTURE_REQUIRED(                   "101-007-7004-1", "Profile picture is required"),
    FILE_SIZE_MAX_LIMIT(                        "101-007-7005-1", "Driver has uploaded a file that exceeds the size limit"),
    EMPTY_STEPS(                                "101-007-7006-1", "Registration steps cannot be empty"),
    INVALID_START_ORDER(                        "101-007-7007-1", "Steps must start with order 1"),
    STEP_GAP(                                   "101-007-7008-1", "Missing step order: "),

    DRIVER_LICENSE_NOT_UPDATE(                  "101-007-7009-1", "Cannot update license - current status does not allow updates"),
    LICENSE_UPDATE_FAILED(                      "101-007-7010-1", "Failed to update driver license"),
    REGISTRATION_STEP_NOT_FOUND(                "101-007-7011-1", "Registration steps not found"),

    REGISTRATION_NOT_FOUND(                     "101-007-7012-1", "Registration is not found"),
    PREVIOUS_STEP_NOT_COMPLETED(                "101-007-7013-1", "Previous registration step is not completed");

    private final String statusCode;
    private final String message;
}