package com.technonext.ridesharing.driverservice.model.entity;

import com.technonext.ridesharing.driverservice.model.entity.base.PublicIdEntity;
import com.technonext.ridesharing.driverservice.model.enums.MethodType;
import com.technonext.ridesharing.driverservice.model.enums.RegulatoryStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Payment Method Registry (ISO 20022 compliant)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "payment_methods")
public class PaymentMethod extends PublicIdEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "method_code", length = 20, nullable = false)
    private String methodCode;

    @Column(name = "method_name", length = 100, nullable = false)
    private String methodName;

    @Enumerated(EnumType.STRING)
    @Column(name = "method_type", length = 20, nullable = false)
    private MethodType methodType;

    @Column(name = "method_category", length = 30, nullable = false)
    private String methodCategory;

    @Column(name = "country_code", length = 2, nullable = false)
    private String countryCode;

    @Column(name = "provider_name", length = 100)
    private String providerName;

    @Column(name = "provider_bic", length = 11)
    private String providerBic;

    @Enumerated(EnumType.STRING)
    @Column(name = "regulatory_status", length = 20)
    @Builder.Default
    private RegulatoryStatus regulatoryStatus = RegulatoryStatus.APPROVED;

    @Column(name = "compliance_level", length = 20)
    @Builder.Default
    private String complianceLevel = "STANDARD";

    @Column(name = "kyc_required")
    @Builder.Default
    private Boolean kycRequired = true;

    @Column(name = "aml_monitoring")
    @Builder.Default
    private Boolean amlMonitoring = true;

    @Column(name = "transaction_limit_daily", precision = 15, scale = 2)
    private BigDecimal transactionLimitDaily;

    @Column(name = "transaction_limit_monthly", precision = 15, scale = 2)
    private BigDecimal transactionLimitMonthly;

    @Column(name = "api_version", length = 10)
    private String apiVersion;

    @Column(name = "webhook_support")
    @Builder.Default
    private Boolean webhookSupport = false;

    @Column(name = "real_time_settlement")
    @Builder.Default
    private Boolean realTimeSettlement = false;

    @Column(name = "settlement_time_hours")
    @Builder.Default
    private Integer settlementTimeHours = 24;

    @Column(name = "icon_url", length = 500)
    private String iconUrl;

    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 999;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "version_number")
    @Builder.Default
    private Integer versionNumber = 1;
}