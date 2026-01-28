package com.technonext.ridesharing.driverservice.constant.statusdictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Preferred Address related status codes & messages.
 */
@Getter
@RequiredArgsConstructor
public enum PreferredAddressStatusDictionary {

    // Success code & messages
    PREFERRED_ADDRESS_SET_SUCCESS(          "101-008-0001-0", "Preferred address set successfully"),
    PREFERRED_ADDRESS_RESET_SUCCESS(        "101-008-0002-0", "Preferred address reset successfully"),
    PREFERRED_ADDRESS_FETCH_SUCCESS(        "101-008-0003-0", "Preferred address retrieved successfully"),
    ALL_PREFERRED_ADDRESSES_FETCH_SUCCESS(  "101-008-0004-0", "All preferred addresses retrieved successfully"),

    // Error code & messages
    PREFERRED_ADDRESS_NOT_FOUND(            "101-008-8001-1", "Preferred address not found"),
    ADDRESS_NOT_FOUND(                      "101-008-8002-1", "Address not found or inactive"),
    PREFERRED_ADDRESS_FETCH_FAILED(         "101-008-8003-1", "Failed to fetch preferred address");

    private final String statusCode;
    private final String message;
}