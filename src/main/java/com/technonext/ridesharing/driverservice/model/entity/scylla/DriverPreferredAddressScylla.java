package com.technonext.ridesharing.driverservice.model.entity.scylla;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.data.cassandra.core.cql.PrimaryKeyType.PARTITIONED;

@Table("driver_preferred_address")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverPreferredAddressScylla {

    @PrimaryKeyColumn(type = PARTITIONED)
    @Column("driver_id")
    private String driverId;

    @PrimaryKeyColumn
    @Column("id")
    private UUID id;

    @PrimaryKeyColumn
    @Column("created_at")
    private LocalDateTime createdAt;

    @Column("display_name")
    private String displayName;

    @Column("geocode_name")
    private String geocodeName;

    @Column("formatted_address")
    private String formattedAddress;

    @Column("latitude")
    private BigDecimal latitude;

    @Column("longitude")
    private BigDecimal longitude;

    @Column("street_number")
    private String streetNumber;

    @Column("street_name")
    private String streetName;

    @Column("city")
    private String city;

    @Column("state")
    private String state;

    @Column("postal_code")
    private String postalCode;

    @Column("country")
    private String country;

    @Column("updated_at")
    private LocalDateTime updatedAt;
}

