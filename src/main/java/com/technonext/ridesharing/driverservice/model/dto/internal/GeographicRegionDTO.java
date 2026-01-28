package com.technonext.ridesharing.driverservice.model.dto.internal;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GeographicRegionDTO {
    private String regionId;
    private String regionCode;
    private String regionName;
    private String regionType;
    private String countryCode;
    private String parentRegionId;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String timezone;
    private Boolean isActive;
}
