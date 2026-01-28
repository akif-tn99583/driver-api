package com.technonext.ridesharing.driverservice.model.entity;

import com.technonext.ridesharing.driverservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "login_sessions",
        indexes = {
                @Index(name = "ux_login_session_active_per_driver", columnList = "driver_id")
        }
)
public class LoginSession extends AuditableEntity {

    @Id
    @Column(name = "session_id", nullable = false, updatable = false)
    private UUID sessionId;

    @Column(name = "driver_id", nullable = false, length = 20)
    private String driverId;

    @Column(name = "device_id", length = 25)
    private String deviceId;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "last_access_at")
    private Instant lastAccessAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "revoked", nullable = false)
    @Builder.Default
    private boolean revoked = false;

    @Column(name = "reason", length = 100)
    private String reason; // e.g., DRIVER_LOGOUT, LOGIN_FROM_ANOTHER_DEVICE

    @Column(name = "token_version", nullable = false)
    @Builder.Default
    private int tokenVersion = 1; // default 1 for new sessions
}
