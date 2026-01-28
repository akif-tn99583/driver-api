package com.technonext.ridesharing.driverservice.model.dto.internal;
import com.technonext.ridesharing.driverservice.annotation.ValidMobileNumber;
import com.technonext.ridesharing.driverservice.constant.MessageConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountLinkAttemptRequest {

    @NotNull(message = MessageConstants.Validation.DRIVER_ID_REQUIRED)
    private Long driverId;

    private Long pendingRegistrationId;

    @NotBlank(message = MessageConstants.Validation.MOBILE_NUMBER_REQUIRED)
    @ValidMobileNumber
    private String mobileNumber;

    @NotBlank(message = MessageConstants.Validation.RESPONSE_STATUS_REQUIRED)
    @Size(max = 30, message = "Status must not exceed 30 characters")
    private String responseStatus;

    private Instant submittedAt;
    private Instant confirmedAt;
}