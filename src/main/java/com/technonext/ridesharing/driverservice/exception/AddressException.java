package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class AddressException extends CommonException{
    public AddressException(String message, String errorCode) {
        super(message, errorCode);
    }
}
