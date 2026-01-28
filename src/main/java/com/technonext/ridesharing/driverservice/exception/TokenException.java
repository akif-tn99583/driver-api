package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class TokenException extends CommonException {

    public TokenException(String message, String errorCode) {
        super(message, errorCode);
    }
}