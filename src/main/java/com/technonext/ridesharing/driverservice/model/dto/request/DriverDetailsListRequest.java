package com.technonext.ridesharing.driverservice.model.dto.request;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverDetailsListRequest {
    
    //@NotEmpty(message = "Driver IDs list cannot be empty")
    private List<String> driverIds;
    
    @Min(value = 0, message = "Page number must be 0 or greater")
    @Builder.Default
    private Integer page = 0;
    
    @Min(value = 1, message = "Page size must be 1 or greater")
    @Builder.Default
    private Integer size = 10;

    @Builder.Default
    private Boolean includeAssignedVehicle = false;

    @Builder.Default
    private Boolean includePreference = false;
}
