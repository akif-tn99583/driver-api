package com.technonext.ridesharing.driverservice.exception;

public class DriverLicenseException extends CommonException {

    public static final String DRIVER_LICENSE_EXISTS = "DRIVER_LICENSE_EXISTS";

    public static final String DRIVER_LICENSE_EXISTS_MESSAGE = "Driver's license entity exists";

    public DriverLicenseException(String message, String errorCode) {
        super(message, errorCode);
    }
}

