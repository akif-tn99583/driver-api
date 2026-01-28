package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class AlgorithmNotFoundException extends Exception {
    private final String errorCode;

    public AlgorithmNotFoundException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
}