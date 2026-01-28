package com.technonext.ridesharing.driverservice.model.dto.response;

import com.technonext.ridesharing.driverservice.model.dto.internal.DeletionEligibilityReasonDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeletionEligibilityResponse {
    private boolean eligible;
    private List<DeletionEligibilityReasonDTO> reasons;
}

