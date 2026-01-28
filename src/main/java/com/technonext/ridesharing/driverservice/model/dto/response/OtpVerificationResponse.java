package com.technonext.ridesharing.driverservice.model.dto.response;

import com.technonext.ridesharing.driverservice.model.dto.internal.DriverDTO;
import com.technonext.ridesharing.driverservice.model.enums.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtpVerificationResponse {
    private String driverId;
    private DriverDTO driver;
}
