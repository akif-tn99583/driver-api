package com.technonext.ridesharing.driverservice.exception;

public class DriverIdentityException extends CommonException {

    public static final String DRIVER_IDENTITY_EXISTS = "DRIVER_IDENTITY_EXISTS";

    public static final String DRIVER_IDENTITY_EXISTS_MESSAGE = "Driver's identity entity exists";

    public DriverIdentityException(String message, String errorCode) {
        super(message, errorCode);
    }
}

