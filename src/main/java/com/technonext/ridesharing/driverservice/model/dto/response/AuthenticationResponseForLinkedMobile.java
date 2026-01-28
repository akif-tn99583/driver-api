package com.technonext.ridesharing.driverservice.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.technonext.ridesharing.driverservice.annotation.JsonDevOnly;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.AuthStatusDictionary;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthenticationResponseForLinkedMobile {
    private String otpGenerationTime;
    private String otpExpirationTime;
    @JsonDevOnly
    private String otp;
    private String loginSessionId;
    AuthStatusDictionary statusResponse;

}
