package com.technonext.ridesharing.driverservice.model.entity;

import com.technonext.ridesharing.driverservice.model.entity.base.PublicIdEntity;
import com.technonext.ridesharing.driverservice.model.enums.*;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "drivers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Driver extends PublicIdEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "mobile_number", unique = true)
    private String mobileNumber;

    @Column(name = "mobile_verified_at")
    private Instant mobileVerifiedAt;

    @Column(name = "email", unique = true, length = 100)
    private String email;

    @Column(name = "email_verified_at")
    private Instant emailVerifiedAt;

    @Column(name = "country_code", length = 5)
    private String countryCode;

    @Column(name = "full_name", length = 100)
    private String fullName;

    @Column(name = "profile_picture_path")
    private String profilePicturePath;

    @Column(name = "profile_picture_version")
    @Builder.Default
    private Integer profilePictureVersion = 1;

    @Column(name = "city_code")
    private String cityCode;

    @Column(name = "city_name")
    private String cityName;

    @Column(name = "service_type_code", length = 30)
    private String serviceTypeCode;

    @Column(name = "service_type_name", length = 30)
    private String serviceTypeName;

    @Column(name = "license_required")
    private Boolean licenseRequired;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "registration_status")
    private RegistrationStatus registrationStatus = RegistrationStatus.NOT_STARTED;

    @Column(name = "referral_code", length = 20)
    private String referralCode;

    @Column(name = "used_referral_code", length = 20)
    private String usedReferralCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_status")
    @Builder.Default
    private AccountStatus accountStatus = AccountStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(name = "suspension_status")
    @Builder.Default
    private SuspensionStatus suspensionStatus = SuspensionStatus.UNSUSPENDED;

    @Enumerated(EnumType.STRING)
    @Column(name = "subscription_status")
    @Builder.Default
    private SubscriptionStatus subscriptionStatus = SubscriptionStatus.INACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status")
    @Builder.Default
    private AvailabilityStatus availabilityStatus = AvailabilityStatus.ONLINE;

    @Column(name = "rating")
    @Builder.Default
    private Double rating = 5.0;

    @Column(name = "total_trips_completed")
    @Builder.Default
    private int totalTripsCompleted = 0;

    @Column(name = "deletion_requested_at")
    private Instant deletionRequestedAt;

    @Column(name = "deletion_reasons", columnDefinition = "TEXT")
    private String deletionReasons;

    @Column(name = "deletion_feedback", columnDefinition = "TEXT")
    private String deletionFeedback;
}