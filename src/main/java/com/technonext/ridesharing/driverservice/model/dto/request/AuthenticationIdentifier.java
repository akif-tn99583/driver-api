package com.technonext.ridesharing.driverservice.model.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.technonext.ridesharing.driverservice.model.enums.IdentifierType;

/**
 * Common interface for authentication requests that may use different identifier types.
 */
public interface AuthenticationIdentifier {
    /**
     * Returns the type of the unique identifier (EMAIL or PHONE or Social ID)
     */
    @JsonIgnore
    IdentifierType getIdentifierType();

    /**
     * Returns the unique identifier used for authentication (email or phone number or Social ID)
     */
    @JsonIgnore
    String getUniqueIdentifier();
    /**
     * Returns the device identifier
     */
    String getDeviceId();
}