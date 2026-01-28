package com.technonext.ridesharing.driverservice.model.dto.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OtpNotificationEvent {

    @JsonProperty("mobile_number")
    private String mobileNumber;

    @JsonProperty("otp")
    private String otp;

    @JsonProperty("timestamp")
    private long timestamp;
}
