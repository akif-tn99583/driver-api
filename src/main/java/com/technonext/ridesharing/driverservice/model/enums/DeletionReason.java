package com.technonext.ridesharing.driverservice.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DeletionReason {
    TOO_EXPENSIVE("too_expensive", "Port You is too expensive"),
    ANOTHER_ACCOUNT("another_account", "I use another Port You account"),
    POOR_USER_EXPERIENCE("poor_user_experience", "User experience is not good"),
    REGION_NOT_AVAILABLE("region_not_available", "I'm moving to a region where Port You does not operate"),
    OTHERS("others", "Others");

    private final String id;
    private final String label;
}

