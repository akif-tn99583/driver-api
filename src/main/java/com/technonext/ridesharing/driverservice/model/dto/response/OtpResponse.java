package com.technonext.ridesharing.driverservice.model.dto.response;

import com.technonext.ridesharing.driverservice.annotation.JsonDevOnly;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtpResponse {
    private String otpGenerationTime;
    private String otpExpirationTime;
    @JsonDevOnly
    private String otp;
    private String loginSessionId;
}
