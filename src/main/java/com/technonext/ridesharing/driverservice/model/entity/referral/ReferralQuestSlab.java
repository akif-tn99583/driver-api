package com.technonext.ridesharing.driverservice.model.entity.referral;

import com.technonext.ridesharing.driverservice.model.entity.base.PublicIdEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "referral_quest_slabs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReferralQuestSlab extends PublicIdEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "quest_config_id", nullable = false)
    private Long questConfigId;

    @Column(name = "target_trips")
    private Integer targetTrips;

    @Column(name = "target_hours")
    private Integer targetHours;

    @Column(name = "reward_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal rewardAmount;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode;

    @Column(name = "window_label", length = 50)
    private String windowLabel;
}


