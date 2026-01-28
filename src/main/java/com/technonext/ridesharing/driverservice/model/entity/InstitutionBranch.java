package com.technonext.ridesharing.driverservice.model.entity;

import com.technonext.ridesharing.driverservice.model.entity.base.PublicIdEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

/**
 * Financial Institution Branches/Offices
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "institution_branches")
public class InstitutionBranch extends PublicIdEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "institution_id", length = 30, nullable = false)
    private String institutionId;

    @Column(name = "region_id", length = 30, nullable = false)
    private String regionId;

    @Column(name = "branch_name", length = 200, nullable = false)
    private String branchName;

    @Column(name = "branch_code", length = 50)
    private String branchCode;

    @Column(name = "branch_type", length = 30)
    @Builder.Default
    private String branchType = "FULL_SERVICE";

    @Column(name = "bic_code", length = 11)
    private String bicCode;

    @Column(name = "routing_number", length = 50)
    private String routingNumber;

    @Column(name = "clearing_code", length = 50)
    private String clearingCode;

    @Column(name = "iban_country_code", length = 2)
    private String ibanCountryCode;

    @Column(name = "iban_check_digits", length = 2)
    private String ibanCheckDigits;

    @Column(name = "address_line1", length = 200)
    private String addressLine1;

    @Column(name = "address_line2", length = 200)
    private String addressLine2;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(name = "region_subdivision", length = 100)
    private String regionSubdivision;

    @Column(name = "phone_number", length = 50)
    private String phoneNumber;

    @Column(name = "email_address", length = 200)
    private String emailAddress;

    @Column(name = "website_url", length = 500)
    private String websiteUrl;

    // Use JdbcTypeCode for JSON handling in Hibernate 6.x
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "operating_hours", columnDefinition = "jsonb")
    private String operatingHours; // Changed to String for JSON storage

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "latitude", precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(name = "version_number")
    @Builder.Default
    private Integer versionNumber = 1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institution_id", referencedColumnName = "id", insertable = false, updatable = false)
    private FinancialInstitution institution;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "region_id", referencedColumnName = "id", insertable = false, updatable = false)
    private GeographicRegion region;
}