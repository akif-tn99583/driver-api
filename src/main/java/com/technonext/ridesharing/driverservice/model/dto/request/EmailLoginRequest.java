package com.technonext.ridesharing.driverservice.model.dto.request;

import com.technonext.ridesharing.driverservice.annotation.ValidMobileNumber;
import com.technonext.ridesharing.driverservice.constant.MessageConstants;
import com.technonext.ridesharing.driverservice.model.enums.IdentifierType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailLoginRequest implements AuthenticationIdentifier {

    @NotBlank(message = MessageConstants.Validation.EMAIL_REQUIRED)
    @Email(message = MessageConstants.Validation.INVALID_EMAIL)
    private String email;

    @NotBlank(message = MessageConstants.Validation.DEVICE_ID_REQUIRED)
    private String deviceId;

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
        return email;
    }

    @Override
    public IdentifierType getIdentifierType() {
        return IdentifierType.EMAIL;
    }
}