package com.technonext.ridesharing.driverservice.model.entity.referral;

import com.technonext.ridesharing.driverservice.model.entity.base.PublicIdEntity;
import jakarta.persistence.*;
import com.technonext.ridesharing.driverservice.model.enums.ReferralStatus;
import lombok.*;

import java.time.Instant;

@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "referrals")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Referral extends PublicIdEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "referrer_driver_id", nullable = false, length = 20)
    private String referrerDriverId;

    @Column(name = "referee_driver_id", length = 20)
    private String refereeDriverId;

    @Column(name = "quest_config_id", nullable = false)
    private Long questConfigId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReferralStatus status;

    @Column(name = "signup_timestamp", nullable = false)
    private Instant signupTimestamp;

    @Column(name = "expiry_timestamp")
    private Instant expiryTimestamp;
}


