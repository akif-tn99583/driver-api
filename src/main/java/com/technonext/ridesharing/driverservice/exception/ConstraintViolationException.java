package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class ConstraintViolationException extends Exception {
    private final String errorCode;

    public ConstraintViolationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
}