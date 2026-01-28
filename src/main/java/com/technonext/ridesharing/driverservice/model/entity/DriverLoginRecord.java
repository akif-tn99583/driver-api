package com.technonext.ridesharing.driverservice.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("driver_login_record")
public class DriverLoginRecord {

    // Composite Primary Key - Partition Key
    @PrimaryKeyColumn(name = "identifier_type", type = PrimaryKeyType.PARTITIONED, ordinal = 0)
    private String identifierType;

    @PrimaryKeyColumn(name = "identifier", type = PrimaryKeyType.PARTITIONED, ordinal = 1)
    private String identifier;

    // Composite Primary Key - Clustering Columns
    @PrimaryKeyColumn(name = "login_session_id", type = PrimaryKeyType.CLUSTERED, ordinal = 0)
    private String loginSessionId;

    @PrimaryKeyColumn(name = "event_timestamp", type = PrimaryKeyType.CLUSTERED, ordinal = 1)
    private Instant eventTimestamp;

    // Event Info
    @Column("event_type")
    private String eventType;  // OTP_REQUESTED, OTP_VERIFIED

    // Acquisition Metadata
    @Column("login_channel")
    private String loginChannel;  // Android, iOS, Web, Facebook

    @Column("login_medium")
    private String loginMedium;  // organic, paid, referral

    @Column("campaign_name")
    private String campaignName;  // eid_offer_2025

    // Preferred Language
    @Column("preferred_language")
    private String preferredLanguage;

    // Location Details
    @Column("city")
    private String city;

    @Column("state")
    private String state;

    @Column("country")
    private String country;

    // Device and App Metadata
    @Column("device_type")
    private String deviceType;   // Mobile, Tablet, Desktop

    @Column("os_version")
    private String osVersion;

    @Column("app_version")
    private String appVersion;

    // First Login Info
    @Column("first_login_at")
    private Instant firstLoginAt;

    // KYC Verification Info
    @Column("kyc_verified")
    private Boolean kycVerified;

    @Column("kyc_verification_at")
    private Instant kycVerificationAt;

    @Column("kyc_rejection_count")
    private Integer kycRejectionCount;

    // Email Verification
    @Column("email_verified")
    private Boolean emailVerified;

    @Column("email_verification_at")
    private Instant emailVerificationAt;

    // Mobile Verification
    @Column("mobile_verified")
    private Boolean mobileVerified;

    @Column("mobile_verification_at")
    private Instant mobileVerificationAt;

    // Referral Details
    @Column("referral_login")
    private Boolean referralLogin;

    @Column("referrer_driver_id")
    private String referrerDriverId;
}
