package com.technonext.ridesharing.driverservice.model.dto.request;

import com.technonext.ridesharing.driverservice.constant.MessageConstants;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MobileOtpVerificationRequest {

    @NotBlank(message = MessageConstants.Validation.MOBILE_NUMBER_REQUIRED)
    private String mobileNumber;

    @NotBlank(message = MessageConstants.Validation.DEVICE_ID_REQUIRED)
    private String deviceId;

    @NotBlank(message = MessageConstants.Validation.OTP_REQUIRED)
    private String otp;

    @NotBlank(message = MessageConstants.Validation.LOGIN_SESSION_ID_REQUIRED)
    private String loginSessionId;
}
