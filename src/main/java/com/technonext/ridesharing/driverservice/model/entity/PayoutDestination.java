package com.technonext.ridesharing.driverservice.model.entity;

import com.technonext.ridesharing.driverservice.model.entity.base.AuditableEntity;
import com.technonext.ridesharing.driverservice.model.entity.base.PublicIdEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Payout destinations - One destination per payment method per driver
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "payout_destinations",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_driver_payment_method",
            columnNames = {"driver_id", "payment_method_id"})
    })
public class PayoutDestination extends PublicIdEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "driver_id", length = 30, nullable = false)
    private String driverId;

    // One destination per payment method per driver
    @Column(name = "payment_method_id", nullable = false)
    private String paymentMethodId;

    // Mobile Wallet fields (for bKash, Nagad, Upay, Rocket)
    @Column(name = "mobile_number", length = 20)
    private String mobileNumber;

    // Bank Account fields
    @Column(name = "financial_institution_id")
    private String financialInstitutionId;

    @Column(name = "institution_branch_id")
    private String institutionBranchId;

    @Column(name = "geographic_region_id")
    private String geographicRegionId;

    @Column(name = "account_number", length = 50)
    private String accountNumber;

    @Column(name = "account_holder_name", length = 100)
    private String accountHolderName;

    @Column(name = "routing_number", length = 50)
    private String routingNumber;

    @Column(name = "is_primary")
    private Boolean isPrimary = false;

    @Column(name = "is_active")
    private Boolean isActive = true;
}