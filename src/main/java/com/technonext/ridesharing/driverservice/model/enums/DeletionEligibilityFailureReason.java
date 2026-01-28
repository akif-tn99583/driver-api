package com.technonext.ridesharing.driverservice.model.enums;

public enum DeletionEligibilityFailureReason {

    TECHNICAL_ERROR(
            0,
            "TECHNICAL_ERROR",
            "Something went wrong",
            "We couldn't verify your account deletion eligibility due to a technical issue. Please try again later."
    ),

    SUSPENDED_ACCOUNT(
            1,
            "SUSPENDED_ACCOUNT",
            "Account Deletion Not Allowed",
            "Your account is suspended. Deletion is not allowed during suspension."
    ),
    ACTIVE_TRIP(
            2,
            "ACTIVE_TRIP",
            "Complete Your Trip First",
            "You’re on an active trip. Please complete it before deleting your account."
    ),
    SCHEDULED_TRIP(
            3,
            "SCHEDULED_TRIP",
            "You Have a Scheduled Trip",
            "Please cancel your scheduled trip before deleting your account."
    ),
    DUE_BALANCE(
            4,
            "DUE_BALANCE",
            "Outstanding Balance",
            "You have a due balance. Please clear it before proceeding."
    ),
    WALLET_BALANCE(
            5,
            "WALLET_BALANCE",
            "Wallet Balance Remaining",
            "Use or withdraw your wallet balance before deleting your account."
    );

    private final int priority;
    private final String code;
    private final String title;
    private final String description;

    DeletionEligibilityFailureReason(int priority,
                                     String code,
                                     String title,
                                     String description) {
        this.priority = priority;
        this.code = code;
        this.title = title;
        this.description = description;
    }

    public int getPriority() { return priority; }
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
}

