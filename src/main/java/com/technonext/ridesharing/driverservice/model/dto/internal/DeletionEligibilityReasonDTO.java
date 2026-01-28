package com.technonext.ridesharing.driverservice.model.dto.internal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeletionEligibilityReasonDTO {
    private String code;
    private String title;
    private String description;
}
