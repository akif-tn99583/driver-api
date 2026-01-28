package com.technonext.ridesharing.driverservice.model.entity.scylla;

import com.technonext.ridesharing.driverservice.model.entity.base.CassandraAuditableEntity;
import lombok.*;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("token_audit")
public class TokenAudit extends CassandraAuditableEntity {

    @PrimaryKeyColumn(name = "driver_id", type = PrimaryKeyType.PARTITIONED)
    private String driverId;

    @PrimaryKeyColumn(name = "event_time", ordinal = 0, type = PrimaryKeyType.CLUSTERED)
    private Instant eventTime;  // time of token event

    @PrimaryKeyColumn(name = "jwt_id", ordinal = 1, type = PrimaryKeyType.CLUSTERED)
    private String jwtId;  // JWT ID

    @Column("session_id")
    private UUID sessionId;

    @Column("token_type")
    private String tokenType;  // ACCESS or REFRESH

    @Column("action")
    private String action;  // ISSUE, REFRESH, LOGOUT, BLACKLIST

    @Column("ip_address")
    private String ipAddress;

    @Column("user_agent")
    private String userAgent;

    @Column("expires_at")
    private Instant expiresAt;

}
