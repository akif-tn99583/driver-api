package com.technonext.ridesharing.driverservice.exception;

import lombok.Getter;

@Getter
public class ConfigurationException extends CommonException {
    public ConfigurationException(String message, String errorCode) {
        super(message, errorCode);
    }
}