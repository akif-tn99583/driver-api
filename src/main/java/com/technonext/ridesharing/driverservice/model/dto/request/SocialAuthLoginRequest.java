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
public class SocialAuthLoginRequest implements AuthenticationIdentifier{

    @NotBlank(message = MessageConstants.Validation.ID_TOKEN_REQUIRED)
    private String idToken;       // Firebase ID token
    @NotBlank(message = MessageConstants.Validation.DEVICE_ID_REQUIRED)
    private String deviceId;    // Device ID from the client

    @NotBlank(message = MessageConstants.Validation.DEVICE_TYPE_REQUIRED)
    private String deviceType;

    @NotBlank(message = MessageConstants.Validation.OS_VERSION_REQUIRED)
    private String osVersion;

    @NotBlank(message = MessageConstants.Validation.APP_VERSION_REQUIRED)
    private String appVersion;

    private String loginChannel;         // Optional
    private String loginMedium;          // Optional
    private String campaignName;         // Optional

    @NotBlank(message = MessageConstants.Validation.PREFERRED_LANGUAGE_REQUIRED)
    private String preferredLanguage;

    private Boolean referralLogin;       // Optional
    private String referrerDriverId;       // Optional

    @NotBlank(message = MessageConstants.Validation.COUNTRY_REQUIRED)
    private String country;

    @Override
    public String getUniqueIdentifier() {
        return idToken;
    }

    @Override
    public IdentifierType getIdentifierType() {
        return IdentifierType.SOCIAL;
    }
}
