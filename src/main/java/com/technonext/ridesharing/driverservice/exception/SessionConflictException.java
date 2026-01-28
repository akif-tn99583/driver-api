package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class SessionConflictException extends CommonException {

    public SessionConflictException(String message, String errorCode) {
        super(message, errorCode);
    }
}
