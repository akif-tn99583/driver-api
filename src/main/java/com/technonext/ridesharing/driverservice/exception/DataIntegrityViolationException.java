package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class DataIntegrityViolationException extends Exception {
    private final String errorCode;

    public DataIntegrityViolationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
}