package com.technonext.ridesharing.driverservice.model.entity;

import com.technonext.ridesharing.driverservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(
        name = "driver_social_apps",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"driver_id", "social_login_auth_provider_id"}),
                @UniqueConstraint(columnNames = {"social_id", "social_login_auth_provider_id"})

        }
)
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverSocialApp extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Foreign key to driver.id */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "driver_id", nullable = false, foreignKey = @ForeignKey(name = "fk_driver_social_app_driver"))
    private Driver driver;

    @Column(name = "social_id", nullable = false, length = 255)
    private String socialId;

    /** Foreign key to social_auth_providers.id */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "social_login_auth_provider_id", nullable = false)
    private SocialLoginAuthProvider socialLoginAuthProvider;

    @Column(name = "verified_at")
    private Instant verifiedAt;
}

