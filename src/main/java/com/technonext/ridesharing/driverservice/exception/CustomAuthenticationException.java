package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class CustomAuthenticationException extends Exception {
    private final String errorCode;
    private final String errorMessage;

    public CustomAuthenticationException(String errorCode, String errorMessage) {
        super(errorMessage);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }
}