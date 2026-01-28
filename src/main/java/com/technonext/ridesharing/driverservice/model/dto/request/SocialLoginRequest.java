package com.technonext.ridesharing.driverservice.model.dto.request;

import com.technonext.ridesharing.driverservice.constant.MessageConstants;
import com.technonext.ridesharing.driverservice.model.enums.IdentifierType;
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
public class SocialLoginRequest implements AuthenticationIdentifier{
    @NotNull(message = MessageConstants.Validation.PROVIDER_REQUIRED)
    private SocialAuthProvider provider;    // e.g., "google" or "facebook" or "apple"
    @NotBlank(message = MessageConstants.Validation.ID_TOKEN_REQUIRED)
    private String idToken;       // Firebase ID token
    @NotBlank(message = MessageConstants.Validation.DEVICE_ID_REQUIRED)
    private String deviceId;    // Device ID from the client

    @Override
    public String getUniqueIdentifier() {
        return idToken;
    }

    @Override
    public IdentifierType getIdentifierType() {
        return IdentifierType.SOCIAL;
    }
}
