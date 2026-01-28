package com.technonext.ridesharing.driverservice.model.entity.referral;

import com.technonext.ridesharing.driverservice.model.entity.base.PublicIdEntity;
import com.technonext.ridesharing.driverservice.model.enums.RewardStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "referral_rewards")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReferralReward extends PublicIdEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "referral_id", nullable = false)
    private Long referralId;

    @Column(name = "slab_id", nullable = false)
    private Long slabId;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "disbursed_timestamp")
    private Instant disbursedTimestamp;

    @Column(name = "wallet_tx_id", length = 100)
    private String walletTxId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RewardStatus status;
}


