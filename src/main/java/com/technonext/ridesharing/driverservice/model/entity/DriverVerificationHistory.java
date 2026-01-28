package com.technonext.ridesharing.driverservice.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "driver_verification_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverVerificationHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "driver_id", nullable = false, unique = true, length = 20)
    private String driverId;

    @Column(name = "verified_by", length = 50)
    private String verifiedBy;
}

