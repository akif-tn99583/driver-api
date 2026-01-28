package com.technonext.ridesharing.driverservice.model.dto.event;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DriverCreatedEvent {

    @JsonProperty("driver_id")
    private String driverId;

    @JsonProperty("mobile_number")
    private String mobileNumber;

    @JsonProperty("full_name")
    private String fullName;

}
