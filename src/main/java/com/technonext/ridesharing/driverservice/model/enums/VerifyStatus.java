package com.technonext.ridesharing.driverservice.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum VerifyStatus {

    @JsonProperty("not_verified")
    NOT_VERIFIED,

    @JsonProperty("in_review")
    IN_REVIEW,

    @JsonProperty("verified")
    VERIFIED,

    @JsonProperty("pending")
    PENDING,

    @JsonProperty("rejected")
    REJECTED,

    @JsonProperty("expired")
    EXPIRED
}