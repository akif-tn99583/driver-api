package com.technonext.ridesharing.driverservice.model.entity;

import com.technonext.ridesharing.driverservice.model.entity.base.PublicIdEntity;
import com.technonext.ridesharing.driverservice.model.enums.IdentityType;
import com.technonext.ridesharing.driverservice.model.enums.RelationType;
import com.technonext.ridesharing.driverservice.model.enums.VerificationStatus;
import com.technonext.ridesharing.driverservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "driver_additional_identities")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverAdditionalIdentity extends PublicIdEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "driver_id", nullable = false)
    private String driverId;

    @Column(name = "identity_number", nullable = false)
    private String identityNumber;

    @Column(name = "name")
    private String name;

    @Column(name = "mobile_number")
    private String mobileNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "relation_type")
    private RelationType relationType;

    @Enumerated(EnumType.STRING)
    @Column(name = "identity_type", nullable = false)
    private IdentityType identityType;

    @Column(name = "identity_front_path")
    private String identityFrontPath;

    @Column(name = "identity_back_path")
    private String identityBackPath;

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