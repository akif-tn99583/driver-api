package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class AuthRegistrationException extends CommonException {

    public AuthRegistrationException(String message, String errorCode) {
        super(message, errorCode);
    }
}