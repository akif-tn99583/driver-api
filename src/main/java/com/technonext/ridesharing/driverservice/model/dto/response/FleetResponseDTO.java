package com.technonext.ridesharing.driverservice.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FleetResponseDTO {
    private String fleetName;
    private String pid;
    private String mobileNumber;
    private FleetOwnerResponse fleetOwner;
    List<VehicleResponseDTO> vehicles;
    List<DriverResponseDTO> drivers;
}