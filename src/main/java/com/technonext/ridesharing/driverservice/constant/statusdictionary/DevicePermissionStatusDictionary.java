package com.technonext.ridesharing.driverservice.constant.statusdictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * AccessPermission related status codes & messages.
 * Last digit: 0 = success, 1 = error
 */
@Getter
@RequiredArgsConstructor
public enum DevicePermissionStatusDictionary {

    // Success codes (last digit = 0)
    PERMISSIONS_SAVED_SUCCESS("101-010-0001-0", "Permissions saved successfully");

    // Error codes (last digit = 1)

    private final String code;
    private final String message;
}
