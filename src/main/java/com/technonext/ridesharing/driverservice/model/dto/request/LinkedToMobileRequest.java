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
public class LinkedToMobileRequest {

    @NotNull(message = MessageConstants.Validation.REQUIRED_WANT_TO_LINK)
    private Boolean wantToLink;

    @NotBlank(message = MessageConstants.Validation.ACCOUNT_LINK_ATTEMPT_ID_REQUIRED)
    private String accountLinkAttemptId;
}
