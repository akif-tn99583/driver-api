package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class AccountLinkAttemptException extends CommonException{
    public AccountLinkAttemptException(String message, String errorCode) {
        super(message, errorCode);
    }

}
