package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class RegistrationException extends CommonException {

    public RegistrationException(String message, String errorCode) {
        super(message, errorCode);
    }
}