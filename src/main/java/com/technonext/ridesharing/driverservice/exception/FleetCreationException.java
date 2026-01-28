package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class FleetCreationException extends CommonException {

    public FleetCreationException(String message, String errorCode) {
        super(message, errorCode);
    }
}