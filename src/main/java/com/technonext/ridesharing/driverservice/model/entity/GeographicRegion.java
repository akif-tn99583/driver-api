package com.technonext.ridesharing.driverservice.model.entity;

import com.technonext.ridesharing.driverservice.model.entity.base.AuditableEntity;
import com.technonext.ridesharing.driverservice.model.entity.base.PublicIdEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Geographic regions (States, Provinces, Districts)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "geographic_regions")
public class GeographicRegion extends PublicIdEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "region_code", length = 20)
    private String regionCode;

    @Column(name = "region_name", length = 200, nullable = false)
    private String regionName;

    @Column(name = "region_type", length = 30, nullable = false)
    private String regionType;

    @Column(name = "country_code", length = 2, nullable = false)
    private String countryCode;

    @Column(name = "parent_region_id", length = 30)
    private String parentRegionId;

    @Column(name = "latitude", precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(name = "timezone", length = 50)
    private String timezone;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "version_number")
    @Builder.Default
    private Integer versionNumber = 1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_region_id", referencedColumnName = "id", insertable = false, updatable = false)
    private GeographicRegion parentRegion;
}