package com.technonext.ridesharing.driverservice.model.entity;

import com.technonext.ridesharing.driverservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "driver_preferred_address")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DriverPreferredAddress extends AuditableEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "driver_id")
    private String driverId;

    @Column(name = "address_id")
    private UUID addressId;
    
    @Column(name = "reset_at")
    private LocalDateTime resetAt;

    @Column(name = "reset")
    @Builder.Default
    private Boolean reset = false;
}
