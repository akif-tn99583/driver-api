package com.technonext.ridesharing.driverservice.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PreferredAddressResponse {
    
    private Long id;
    
    @JsonProperty("driver_id")
    private String driverId;
    
    @JsonProperty("group_name")
    private String groupName;
    
    @JsonProperty("display_name")
    private String displayName;
    
    @JsonProperty("geocode_name")
    private String geocodeName;
    
    @JsonProperty("formatted_address")
    private String formattedAddress;
    
    private BigDecimal latitude;
    private BigDecimal longitude;
    
    @JsonProperty("street_number")
    private String streetNumber;
    
    @JsonProperty("street_name")
    private String streetName;
    
    private String city;
    private String state;
    
    @JsonProperty("postal_code")
    private String postalCode;
    
    private String country;
    private Integer priority;

}
