package com.technonext.ridesharing.driverservice.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.technonext.ridesharing.driverservice.model.entity.base.AuditableEntity;
import com.technonext.ridesharing.driverservice.model.entity.base.PublicIdEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "registration_steps")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false, exclude = {"driverRegistration"})
@ToString(exclude = {"driverRegistration"})
public class RegistrationStep extends PublicIdEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "driver_registration_id", referencedColumnName = "id", nullable = false)
    @JsonIgnore
    private DriverRegistration driverRegistration;

    @Column(name = "step_name")
    private String stepName;

    @Column(name = "step_order")
    private Integer stepOrder;

    @Column(name = "is_completed")
    @Builder.Default
    private boolean isCompleted = false;

    @Column(name = "completed_at")
    private Instant completedAt;
}