package com.technonext.ridesharing.driverservice.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.ridesharing.driverservice.model.enums.*;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DriverDetailResponse {

    private String driverId;
    private String name;
    private String mobileNumber;
    private String email;
    private String profilePictureUrl;
    private Integer profilePictureVersion;
    private AccountStatus accountStatus;
    private AvailabilityStatus availabilityStatus;
    private RegistrationStatus registrationStatus;
    private Double rating;

    @JsonProperty("country_code")
    private String countryCode;
    
    @JsonProperty("city_code")
    private String cityCode;
    
    @JsonProperty("city_name")
    private String cityName;
    
    @JsonProperty("service_type_code")
    private String serviceTypeCode;
    
    @JsonProperty("service_type_name")
    private String serviceTypeName;
    
    @JsonProperty("license_required")
    private Boolean licenseRequired;

    @JsonProperty("suspension_status")
    private SuspensionStatus suspensionStatus;
    
    @JsonProperty("subscription_status")
    private SubscriptionStatus subscriptionStatus;

    @JsonProperty("roles")
    private String[] roles;
    
    @JsonProperty("account_status_details")
    private DriverAccountStatusResponse accountStatusDetails;
    
    @JsonProperty("preferred_destinations")
    private PreferredAddressResponse preferredDestinations;
    
    @JsonProperty("assigned_vehicle")
    private AssignedVehicleResponse assignedVehicle;

    @JsonProperty("referral_code")
    private String referralCode;

    @JsonProperty("used_referral_code")
    private String usedReferralCode;

    @JsonProperty("total_ride")
    private String totalRide;

    @JsonProperty("preferences")
    private Object preferences;
}
