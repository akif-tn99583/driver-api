package com.technonext.ridesharing.driverservice.model.dto.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmsPayload {

    @JsonProperty("to")
    private String to;

    @JsonProperty("body")
    private String body;

    @JsonProperty("unicode")
    private Boolean unicode;

    @JsonProperty("senderId")
    private String senderId;

    @JsonProperty("region")
    private String region;
}
