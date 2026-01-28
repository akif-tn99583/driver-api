package com.technonext.ridesharing.driverservice.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.ridesharing.driverservice.annotation.ValidMobileNumber;
import com.technonext.ridesharing.driverservice.annotation.ValidName;
import com.technonext.ridesharing.driverservice.constant.MessageConstants;
import com.technonext.ridesharing.driverservice.model.enums.IdentityType;
import com.technonext.ridesharing.driverservice.model.enums.RelationType;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
public class DriverAdditionalIdentityRequest {
    @ValidName
    private String name;

    @NotBlank(message = "Identity number is required")
    @JsonProperty("identity_number")
    private String identityNumber;

    @NotNull(message = "Identity type is required")
    @JsonProperty("identity_type")
    private IdentityType identityType;

    @NotBlank(message = MessageConstants.Validation.MOBILE_NUMBER_REQUIRED)
    @ValidMobileNumber
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "relation_type")
    private RelationType relationType;
}