package com.technonext.ridesharing.driverservice.model.enums;

public enum RegistrationStatus {
    NOT_STARTED,            // Initial state after OTP verification. User can start registration
    IN_PROGRESS,            // User has started registration and is submitting documents/steps
    PENDING,                // All documents submitted, awaiting admin verification
    VERIFICATION_IN_PROGRESS,// One or more documents are approved by admin.
    VERIFIED,               // Registration approved by admin. Driver can accept user
    REJECTED,               // Registration rejected by admin. User can restart registration
    EXPIRED,                // Registration expired due to inactivity or time limits
    NOT_VERIFIED
}