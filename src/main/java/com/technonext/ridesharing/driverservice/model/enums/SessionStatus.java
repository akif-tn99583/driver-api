package com.technonext.ridesharing.driverservice.model.enums;

public enum SessionStatus {
    VALID,
    EXPIRED,       // session not found / expired
    INVALID,       // session mismatch / device mismatch / tokenVersion mismatch / reverse mapping failed
}
