package com.technonext.ridesharing.driverservice.model.enums.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorLevel {
    INFO("Informational message"),
    WARN("Warning message"),
    ERROR("Error message"),
    FATAL("Fatal error");

    private final String description;
}
