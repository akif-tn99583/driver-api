package com.technonext.ridesharing.driverservice.constant.statusdictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Driver preferences related status codes & messages.
 */
@Getter
@RequiredArgsConstructor
public enum DriverPreferencesStatusDictionary {

    // Success code & messages
    PREFERENCES_FETCH_SUCCESS(      "101-009-0001-0", "Driver preferences fetched successfully"),
    PREFERENCES_UPDATE_SUCCESS(     "101-009-0002-0", "Preferences updated successfully");

    private final String statusCode;
    private final String message;
}