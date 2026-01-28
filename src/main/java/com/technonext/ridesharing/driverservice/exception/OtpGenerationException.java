package com.technonext.ridesharing.driverservice.exception;


import lombok.Getter;

@Getter
public class OtpGenerationException extends Exception implements ErrorCodeProvider {
    private final String errorCode;

    public OtpGenerationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

}
