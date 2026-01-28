package com.technonext.ridesharing.driverservice.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum TripStatus {
    @JsonProperty("paired")
    PAIRED,
    @JsonProperty("go_to_pickup")
    GO_TO_PICKUP,
    @JsonProperty("arrived")
    ARRIVED,
    @JsonProperty("start")
    START,
    @JsonProperty("stoppage")
    STOPPAGE,
    @JsonProperty("end")
    END,
    @JsonProperty("cancelled")
    CANCELLED,
    @JsonProperty("cash_collected")
    CASH_COLLECTED,
}
