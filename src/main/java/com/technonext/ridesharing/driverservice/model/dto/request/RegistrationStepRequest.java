package com.technonext.ridesharing.driverservice.model.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationStepRequest implements Comparable<RegistrationStepRequest> {

    @NotNull(message = "Step order is required")
    @Min(value = 1, message = "Step order must be at least 1")
    private Integer stepOrder;

    @NotBlank(message = "Step name is required")
    private String stepName;

    @Override
    public int compareTo(RegistrationStepRequest other) {
        return this.stepOrder.compareTo(other.stepOrder);
    }
}