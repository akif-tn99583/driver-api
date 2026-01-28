package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class AuthenticationException extends CommonException {

    public AuthenticationException(String message, String errorCode) {
        super(message, errorCode);
    }
}