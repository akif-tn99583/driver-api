package com.technonext.ridesharing.driverservice.model.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.SortedSet;
import java.util.TreeSet;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationRequest {

    @NotBlank(message = "City code is required")
    private String cityCode;

    @NotBlank(message = "City name is required")
    private String cityName;

    @NotBlank(message = "Service type code is required")
    private String serviceTypeCode;

    @NotBlank(message = "Service type name is required")
    private String serviceTypeName;

    @Builder.Default
    @NotEmpty(message = "Steps cannot be empty")
    @Valid
    private SortedSet<RegistrationStepRequest> steps = new TreeSet<>();
}

