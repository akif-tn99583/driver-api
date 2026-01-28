package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class PendingRegistrationException extends CommonException{
    public PendingRegistrationException(String message, String errorCode) {
        super(message, errorCode);
    }
}
