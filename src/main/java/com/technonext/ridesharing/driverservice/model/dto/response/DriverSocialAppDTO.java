package com.technonext.ridesharing.driverservice.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverSocialAppDTO {
    private Long id;
    private Long driverId;  // reference to Driver's ID
    private String socialId;
    private String socialAuthProviderName;
    private Instant verifiedAt;
}
