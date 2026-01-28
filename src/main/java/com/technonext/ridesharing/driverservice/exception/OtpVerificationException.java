package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class OtpVerificationException extends CommonException  {

    public OtpVerificationException(String message, String errorCode) {
        super(message, errorCode);
    }
}
