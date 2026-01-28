package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class RefreshTokenException extends CommonException{
    public static final class Messages{
        public static final String INVALID_TOKEN = "Invalid token";
    }

    public static final class Codes{
        public static final String INVALID_TOKEN = "INVALID_TOKEN";
    }


    public RefreshTokenException(String message, String errorCode) {
        super(message, errorCode);
    }
}
