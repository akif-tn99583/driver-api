package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class ValidationException extends CommonException {

    public ValidationException(String message, String errorCode) {
        super(message, errorCode);
    }
}