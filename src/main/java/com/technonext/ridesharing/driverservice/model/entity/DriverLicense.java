package com.technonext.ridesharing.driverservice.model.entity;

import com.technonext.ridesharing.driverservice.model.entity.base.PublicIdEntity;
import com.technonext.ridesharing.driverservice.model.enums.LicenseType;
import com.technonext.ridesharing.driverservice.model.enums.VerificationStatus;
import com.technonext.ridesharing.driverservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "driver_licenses")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverLicense extends PublicIdEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "driver_id", unique = true, nullable = false)
    private String driverId;

    @Column(name = "license_number", nullable = false)
    private String licenseNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "license_type", nullable = false)
    private LicenseType licenseType;

    @Column(name = "license_front_path")
    private String licenseFrontPath;

    @Column(name = "license_back_path")
    private String licenseBackPath;

    @Column(name = "issue_date")
    private LocalDate issueDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "issuing_authority")
    private String issuingAuthority;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status")
    @Builder.Default
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    @Column(name = "verification_notes")
    private String verificationNotes;

    @Column(name = "verified_by")
    private String verifiedBy;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "version", nullable = false)
    private Integer version;

    @Column(name = "assignee")
    private String assignee;

    @Column(name = "expire_at")
    private Instant expireAt;
}