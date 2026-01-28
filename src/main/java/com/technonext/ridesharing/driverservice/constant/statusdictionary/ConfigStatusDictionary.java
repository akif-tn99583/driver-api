package com.technonext.ridesharing.driverservice.constant.statusdictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Configuration related status codes & messages.
 */
@Getter
@RequiredArgsConstructor
public enum ConfigStatusDictionary {

    // Success code & messages
    CONFIG_FETCHED(                 "101-003-0001-0", "App config fetched successfully"),

    // Error code & messages
    FAILED_FETCH_CONFIG(            "101-003-1001-1", "Failed to fetch app config"),
    FAILED_FETCH_CONFIG_VERSION(    "101-003-1001-1", "Failed to fetch config version");

    private final String statusCode;
    private final String message;
}