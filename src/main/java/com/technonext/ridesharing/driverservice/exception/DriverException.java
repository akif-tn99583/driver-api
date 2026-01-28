package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class DriverException extends CommonException {

    public DriverException(String message, String errorCode) {
        super(message, errorCode);
    }

    public DriverException(String message, String errorCode, Throwable cause) {
        super(message, errorCode, cause);
    }

}