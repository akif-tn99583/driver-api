package com.technonext.ridesharing.driverservice.model.enums;

public enum AccountStatus {
    REGISTRATION_INCOMPLETE,            // Initial state after account creation
    INACTIVE,                           // Missing required information or verifications
    ACTIVE,                             // After Registration and able to operate with no issues
    SUSPENDED,                          // Temporarily disabled (can be reactivated)
    BLOCKED,                            // Permanently disabled
    REQUESTED_FOR_DELETION,             // Account marked for deletion, in grace period
    DELETE                              // Account permanently deleted
}

