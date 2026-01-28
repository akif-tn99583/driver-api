package com.technonext.ridesharing.driverservice.model.entity;

import com.technonext.ridesharing.driverservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "addresses")
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Address extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "driver_id", nullable = false)
    private String driverId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "address_type_id", nullable = false)
    private AddressType addressType;

    @Column(name = "group_name")
    private String groupName;

    @Column(name = "display_name")
    private String displayName;

    private Integer priority;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true; // default to true

    @Column(name = "geocode_name")
    private String geocodeName;

    @Column(name = "formatted_address")
    private String formattedAddress;

    @Column(name = "latitude")
    @DecimalMin(value = "-90.0", message = "Latitude must be greater than or equal to -90.0")
    @DecimalMax(value = "90.0", message = "Latitude must be less than or equal to 90.0")
    private BigDecimal lat;

    @Column(name = "longitude")
    @DecimalMin(value = "-180.0", message = "Longitude must be greater than or equal to -180.0")
    @DecimalMax(value = "180.0", message = "Longitude must be less than or equal to 180.0")
    private BigDecimal lng;

    @Column(name = "street_number")
    private String streetNumber;

    @Column(name = "street_name")
    private String streetName;

    private String city;
    private String state;

    @Column(name = "postal_code")
    private String postalCode;

    private String country;

}
