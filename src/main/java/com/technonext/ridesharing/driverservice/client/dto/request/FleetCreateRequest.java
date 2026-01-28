package com.technonext.ridesharing.driverservice.client.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FleetCreateRequest {

    @JsonProperty("driver_id")
    private String driverId;

    @JsonProperty("mobile_number")
    private String mobileNumber;
}