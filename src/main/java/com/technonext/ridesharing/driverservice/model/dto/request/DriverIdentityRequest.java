package com.technonext.ridesharing.driverservice.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.ridesharing.driverservice.model.enums.IdentityType;
import com.technonext.ridesharing.driverservice.annotation.ValidName;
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
public class DriverIdentityRequest {
    @ValidName
    private String name;

    @NotBlank(message = "Identity number is required")
    @JsonProperty("identity_number")
    private String identityNumber;

    @NotNull(message = "Identity type is required")
    @JsonProperty("identity_type")
    private IdentityType identityType;

    @JsonProperty("referral_code")
    private String referralCode;
}