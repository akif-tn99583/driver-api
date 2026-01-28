package com.technonext.ridesharing.driverservice.model.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.technonext.ridesharing.driverservice.model.enums.RegistrationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationStepUpdateResponse {
    private String registrationId;
    private String stepId;
    private RegistrationStatus registrationStatus;
    @JsonIgnore
    private boolean NewlyCompleted;
}
