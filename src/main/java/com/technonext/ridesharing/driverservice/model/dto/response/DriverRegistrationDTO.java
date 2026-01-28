package com.technonext.ridesharing.driverservice.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverRegistrationDTO {
    private String registrationId;
    private String driverId;
    private Integer currentStep;
    @Builder.Default
    private Set<RegistrationStepDTO> registrationSteps = new HashSet<>();
}
