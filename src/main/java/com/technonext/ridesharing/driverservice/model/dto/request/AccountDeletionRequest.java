package com.technonext.ridesharing.driverservice.model.dto.request;

import com.technonext.ridesharing.driverservice.constant.MessageConstants;
import com.technonext.ridesharing.driverservice.model.enums.DeletionReason;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountDeletionRequest {

    @NotEmpty(message = MessageConstants.Validation.DELETION_REASONS_REQUIRED)
    private List<DeletionReason> deletionReasons;

    private String feedback;

    @NotBlank(message = MessageConstants.Validation.OTP_REQUIRED)
    private String otp;

    @NotBlank(message = MessageConstants.Validation.DEVICE_ID_REQUIRED)
    private String deviceId;
}

