package com.technonext.ridesharing.driverservice.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "social_Login_auth_providers")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SocialLoginAuthProvider {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "provider_name", nullable = false, unique = true)
    private String providerName;
}
