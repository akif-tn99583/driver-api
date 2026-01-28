package com.technonext.ridesharing.driverservice.constant.statusdictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Address-related status codes and messages.
 */
@Getter
@RequiredArgsConstructor
public enum AddressStatusDictionary {

    // Success code & messages
    ADDRESS_FETCH_SUCCESS(              "101-002-0001-0", "Addresses fetched successfully"),
    ADDRESS_SAVED_SUCCESS(              "101-002-0002-0", "Address saved successfully"),
    ADDRESS_UPDATE_SUCCESS(             "101-002-0003-0", "Address updated successfully"),
    ADDRESS_DELETE_SUCCESS(             "101-002-0004-0", "Address deleted successfully"),

    // Error code & messages
    ADDRESS_TYPE_NOT_FOUND(             "101-002-1001-1", "Invalid address type"),
    ADDRESS_FETCH_FAILED(               "101-002-1002-1", "Failed to fetch user addresses"),
    ADDRESS_NOT_FOUND(                  "101-002-1003-1", "Address not found or access denied"),
    ADDRESS_ALREADY_EXISTS(             "101-002-1004-1", "Duplicate address exists"),
    RESTRICT_MULTIPLE_ADDRESS(          "101-002-1005-1", "It's not allowed to create multiple address for WORK/HOME"),
    DISPLAY_NAME_REQUIRED(              "101-002-1006-1", "Display name is required"),
    EXCEEDS_MAX_SAVED_ADDRESS_LIMIT(    "101-002-1007-1", "You have reached the maximum number of saved addresses allowed");

    private final String statusCode;
    private final String message;
}