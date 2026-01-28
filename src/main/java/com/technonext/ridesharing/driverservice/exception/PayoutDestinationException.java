package com.technonext.ridesharing.driverservice.exception;

public class PayoutDestinationException extends CommonException {

    public PayoutDestinationException(String message, String errorCode) {
        super(message, errorCode);
    }

    public PayoutDestinationException(String message, String errorCode, Throwable cause) {
        super(message, errorCode, cause);
    }
}