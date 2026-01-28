package com.technonext.ridesharing.driverservice.model.entity;

import com.technonext.ridesharing.driverservice.model.entity.base.PublicIdEntity;
import com.technonext.ridesharing.driverservice.model.enums.PendingRegistrationStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.*;

@Entity
@Table(name = "pending_registrations")
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingRegistration extends PublicIdEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "social_id", length = 255)
    private String socialId;

    @Column(name = "social_auth_provider", length = 30)
    private String socialAuthProvider;

    @Column(name = "email", length = 100)
    @Email
    private String email;

    @Column(name = "email_login", nullable = false)
    @Builder.Default
    private boolean emailLogin = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private PendingRegistrationStatus status;

}
