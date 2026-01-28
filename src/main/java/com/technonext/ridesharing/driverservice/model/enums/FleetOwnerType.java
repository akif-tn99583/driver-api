package com.technonext.ridesharing.driverservice.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum FleetOwnerType {

    @JsonProperty("driver")
    DRIVER,

    @JsonProperty("manager")
    MANAGER
}
