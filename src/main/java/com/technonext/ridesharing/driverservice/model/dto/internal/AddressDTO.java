package com.technonext.ridesharing.driverservice.model.dto.internal;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
public class AddressDTO {
    private Long id;
    private String displayName;
    private String geocodeName;
    private String formattedAddress;
    private BigDecimal lat;
    private BigDecimal lng;
    private String city;
    private String country;
    private boolean active;
}
