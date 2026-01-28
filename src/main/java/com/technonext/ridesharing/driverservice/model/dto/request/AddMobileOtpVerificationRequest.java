package com.technonext.ridesharing.driverservice.model.dto.request;


import com.technonext.ridesharing.driverservice.annotation.ValidMobileNumber;
import com.technonext.ridesharing.driverservice.constant.MessageConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddMobileOtpVerificationRequest {
    @NotBlank(message = MessageConstants.Validation.OTP_REQUIRED)
    private String otp;

    @NotBlank(message = MessageConstants.Validation.MOBILE_NUMBER_REQUIRED)
    @ValidMobileNumber
    private String mobileNumber;
}
