package com.technonext.ridesharing.driverservice.model.entity.referral;

import com.technonext.ridesharing.driverservice.model.entity.base.PublicIdEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "referral_progress")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReferralProgress extends PublicIdEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "referral_id", nullable = false)
    private Long referralId;

    @Column(name = "trips_completed", nullable = false)
    private Integer tripsCompleted;

    @Column(name = "online_minutes", nullable = false)
    private Integer onlineMinutes;

    @Column(name = "last_calculation_timestamp")
    private Instant lastCalculationTimestamp;

    @Column(name = "as_of_date", nullable = false)
    private LocalDate asOfDate;
}


