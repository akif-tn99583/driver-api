package com.technonext.ridesharing.driverservice.model.entity;

import com.technonext.ridesharing.driverservice.model.entity.base.PublicIdEntity;
import com.technonext.ridesharing.driverservice.model.enums.InstitutionType;
import com.technonext.ridesharing.driverservice.model.enums.OperationalStatus;
import jakarta.persistence.*;
import lombok.*;

/**
 * Financial Institutions (Banks, EMIs, Payment Service Providers)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "financial_institutions")
public class FinancialInstitution extends PublicIdEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "institution_name", length = 200, nullable = false)
    private String institutionName;

    @Column(name = "legal_name", length = 300)
    private String legalName;

    @Column(name = "bic_code", length = 11, unique = true)
    private String bicCode;

    @Column(name = "lei_code", length = 20, unique = true)
    private String leiCode;

    @Column(name = "national_id", length = 50)
    private String nationalId;

    @Enumerated(EnumType.STRING)
    @Column(name = "institution_type", length = 30, nullable = false)
    private InstitutionType institutionType;

    @Column(name = "institution_category", length = 30)
    private String institutionCategory;

    @Column(name = "country_code", length = 2, nullable = false)
    private String countryCode;

    @Column(name = "headquarters_country", length = 2)
    private String headquartersCountry;

    @Column(name = "primary_regulator", length = 100)
    private String primaryRegulator;

    @Column(name = "license_number", length = 100)
    private String licenseNumber;

    @Column(name = "license_type", length = 50)
    private String licenseType;

    @Enumerated(EnumType.STRING)
    @Column(name = "operational_status", length = 20)
    @Builder.Default
    private OperationalStatus operationalStatus = OperationalStatus.ACTIVE;

    @Column(name = "risk_rating", length = 20)
    @Builder.Default
    private String riskRating = "MEDIUM";

    @Column(name = "credit_rating", length = 10)
    private String creditRating;

    @Column(name = "api_base_url", length = 500)
    private String apiBaseUrl;

    @Column(name = "webhook_url", length = 500)
    private String webhookUrl;

    @Column(name = "supports_iso20022")
    @Builder.Default
    private Boolean supportsIso20022 = false;

    @Column(name = "supports_swift")
    @Builder.Default
    private Boolean supportsSwift = false;

    @Column(name = "website_url", length = 500)
    private String websiteUrl;

    @Column(name = "support_email", length = 200)
    private String supportEmail;

    @Column(name = "support_phone", length = 50)
    private String supportPhone;

    @Column(name = "version_number")
    @Builder.Default
    private Integer versionNumber = 1;
}