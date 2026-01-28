package com.technonext.ridesharing.driverservice.model.entity.referral;

import com.technonext.ridesharing.driverservice.model.entity.base.PublicIdEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "referral_quest_configs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReferralQuestConfig extends PublicIdEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "config_name", nullable = false, length = 100)
    private String configName;

    @Column(name = "start_rule", length = 100)
    private String startRule;

    @Column(name = "duration_hours", nullable = false)
    private Integer durationHours;

    @Column(name = "effective_from")
    private Instant effectiveFrom;

    @Column(name = "effective_to")
    private Instant effectiveTo;
}


