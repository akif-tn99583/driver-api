package com.technonext.ridesharing.driverservice.model.enums;

import java.util.Arrays;

public enum ServiceType {
    CAR(true),
    BIKE(true),
    CNG(true),
    CYCLIST(false),
    WALKER(false);

    private final boolean requiresLicense;

    ServiceType(boolean requiresLicense) {
        this.requiresLicense = requiresLicense;
    }

    public boolean requiresLicense() {
        return requiresLicense;
    }

    public static ServiceType fromName(String name) {
        return Arrays.stream(values())
                .filter(type -> type.name().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported service type: " + name));
    }
}
