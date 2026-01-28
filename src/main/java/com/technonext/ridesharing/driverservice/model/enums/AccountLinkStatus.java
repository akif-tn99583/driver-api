package com.technonext.ridesharing.driverservice.model.enums;

public enum AccountLinkStatus {
    PENDING,          // initial state, awaiting driver confirmation
    LINK_REQUESTED,   // driver agreed to link, OTP verification pending or in progress
    CONFIRMED,        // driver OTP verified, link confirmed
    LINKED_SUCCESSFULLY,
    FAILED,           // driver attempt failed or aborted
}
