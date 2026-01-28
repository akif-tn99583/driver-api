package com.technonext.ridesharing.driverservice.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.technonext.ridesharing.driverservice.annotation.JsonDevOnly;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.AuthStatusDictionary;
import lombok.*;

@Data
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthenticationResponseForRequiredMobile {
    private String otpGenerationTime;
    private String otpExpirationTime;
    @JsonDevOnly
    private String otp;
    private String loginSessionId;
    private AuthStatusDictionary statusResponse;
    private String accountLinkAttemptId;
}

