package com.technonext.ridesharing.driverservice.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeletionConditionCheckResponse {
    private boolean canProceedWithDeletion;
    private boolean allOngoingRidesComplete;
    private boolean allScheduledRidesCancelled;
    private String message;
}

