package com.technonext.ridesharing.driverservice.model.entity;

import lombok.*;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.*;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("driver_verification_qa")
public class DriverVerificationQa {

    @PrimaryKeyColumn(name = "id", type = PrimaryKeyType.PARTITIONED)
    private UUID id;

    @PrimaryKeyColumn(name = "verified_at", type = PrimaryKeyType.CLUSTERED, ordinal = 0)
    private Instant verifiedAt;

    @Column("driver_verification_history_id")
    private String driverVerificationHistoryId;

    @Column("question")
    private String question;

    @Column("answer")
    private String answer;

    @Column("comment")
    private String comment;

    @Column("verified_by")
    private String verifiedBy;
}
