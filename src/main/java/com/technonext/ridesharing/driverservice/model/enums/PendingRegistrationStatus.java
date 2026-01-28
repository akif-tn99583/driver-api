package com.technonext.ridesharing.driverservice.model.enums;

public enum PendingRegistrationStatus {
    // Registration started but not yet completed
    PENDING,

    // Registration details saved but final confirmation not completed
    SAVE_DONE,

    // Registration failed
    FAILED        // Registration failed
}
