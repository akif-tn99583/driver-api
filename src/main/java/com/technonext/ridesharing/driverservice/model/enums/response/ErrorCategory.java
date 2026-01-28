package com.technonext.ridesharing.driverservice.model.enums.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCategory {
    VALIDATION("Validation error"),
    BUSINESS("Business error"),
    TECHNICAL("Technical error"),
    SECURITY("Security error");

    private final String description;
}
