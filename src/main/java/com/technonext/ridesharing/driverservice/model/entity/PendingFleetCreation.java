package com.technonext.ridesharing.driverservice.model.entity;

import com.technonext.ridesharing.driverservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

@EqualsAndHashCode(callSuper = false) // exclude auditing fields from equals/hashCode
@Entity
@Table(name = "pending_fleet_creations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingFleetCreation extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "driver_id", nullable = false, length = 20)
    private String driverId;

    @Column(name = "mobile_number", nullable = false, length = 20)
    private String mobileNumber;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;
}
