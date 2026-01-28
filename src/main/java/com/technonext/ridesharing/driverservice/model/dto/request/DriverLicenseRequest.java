package com.technonext.ridesharing.driverservice.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.ridesharing.driverservice.model.enums.LicenseType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverLicenseRequest {

    @NotBlank(message = "License number is required")
    @JsonProperty("license_number")
    private String licenseNumber;

    @NotNull(message = "License type is required")
    @JsonProperty("license_type")
    private LicenseType licenseType;

    @NotNull(message = "Expiry date is required")
    @JsonProperty("expiry_date")
    private LocalDate expiryDate;

}