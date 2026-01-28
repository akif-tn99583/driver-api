package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class InvalidRegistrationStepsException extends CommonException {

    public InvalidRegistrationStepsException(String message, String errorCode) {
        super(message, errorCode);
    }
}