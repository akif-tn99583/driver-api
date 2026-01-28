package com.technonext.ridesharing.driverservice.model.dto.request;

import com.technonext.ridesharing.driverservice.constant.MessageConstants;
import com.technonext.ridesharing.driverservice.model.enums.SocialAuthProvider;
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
public class SocialAccountConnectOrDisconnectRequest {
    @NotBlank(message = MessageConstants.Validation.ID_TOKEN_REQUIRED)
    private String idToken;

    @NotNull(message = MessageConstants.Validation.SOCIAL_AUTH_PROVIDER_REQUIRED)
    private SocialAuthProvider socialAuthProvider;  // e.g., "facebook", "google", "apple"

}
