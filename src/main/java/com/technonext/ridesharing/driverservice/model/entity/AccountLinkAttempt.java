package com.technonext.ridesharing.driverservice.model.entity;

import com.technonext.ridesharing.driverservice.annotation.ValidMobileNumber;
import com.technonext.ridesharing.driverservice.model.entity.base.PublicIdEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "account_link_attempts")
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountLinkAttempt extends PublicIdEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Foreign key to drivers.id */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "driver_id", nullable = false, foreignKey = @ForeignKey(name = "fk_account_link_driver"))
    private Driver driver;

    /** Foreign key to pending_registrations.id */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pending_registration_id", foreignKey = @ForeignKey(name = "fk_account_link_pending_reg"))
    private PendingRegistration pendingRegistration;

    @Column(name = "mobile_number", nullable = false, length = 20)
    @ValidMobileNumber
    private String mobileNumber;

    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "submitted_at", nullable = false)
    @Builder.Default
    private Instant submittedAt = Instant.now();

    @Column(name = "confirmed_at")
    private Instant confirmedAt;
}
