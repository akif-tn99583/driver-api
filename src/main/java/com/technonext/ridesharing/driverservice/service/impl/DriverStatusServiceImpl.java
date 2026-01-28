package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.client.FleetClient;
import com.technonext.ridesharing.driverservice.model.dto.response.AssignedVehicleResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.ExternalDriverStatusResponse;
import com.technonext.ridesharing.driverservice.service.DriverStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Service
@Log4j2
@RequiredArgsConstructor
public class DriverStatusServiceImpl implements DriverStatusService {

    private final FleetClient fleetClient;

    @Override
    public AssignedVehicleResponse getDriverStatusDetails(String driverId) {
        try {
            log.info("Fetching driver-vehicle details from Fleet for driver PID: {}", driverId);
            ExternalDriverStatusResponse externalResponse = fleetClient.getDriverVehicleDetailsByPid(driverId);
            
            if (externalResponse == null || externalResponse.getData() == null) {
                log.warn("No data received from external API for driver ID: {}", driverId);
                return null;
            }

            ExternalDriverStatusResponse.ExternalDriverStatusData data = externalResponse.getData();
            ExternalDriverStatusResponse.ExternalAssignedVehicle externalVehicle = data.getAssignedVehicle();

            if (externalVehicle == null || externalVehicle.getVehicleDetails() == null) {
                log.warn("No vehicle details found for driver ID: {}", driverId);
                return null;
            }

            ExternalDriverStatusResponse.ExternalVehicleDetails vehicleDetails = externalVehicle.getVehicleDetails();

            // Transform the external response to our desired format
            AssignedVehicleResponse assignedVehicle = AssignedVehicleResponse.builder()
                    .serviceType(data.getServiceType())
                    .serviceOption(data.getServiceOption())
                    .name(vehicleDetails.getBrand() + " " + vehicleDetails.getModel() + " " + vehicleDetails.getYear())
                    .model(vehicleDetails.getModel())
                    .brand(vehicleDetails.getBrand())
                    .year(parseYear(vehicleDetails.getYear()))
                    .color(vehicleDetails.getColor())
                    .numberPlate(externalVehicle.getVehicleRegistrationDetails() != null ? 
                            externalVehicle.getVehicleRegistrationDetails().getPlateNumber() : null)
                    .build();

            log.info("Successfully transformed vehicle data for driver ID: {}", driverId);
            return assignedVehicle;

        } catch (Exception e) {
            log.error("Error fetching driver status details for driver ID {}: {}", driverId, e.getMessage(), e);
            return null;
        }
    }

    private Integer parseYear(String yearString) {
        try {
            return Integer.parseInt(yearString);
        } catch (NumberFormatException e) {
            log.warn("Could not parse year: {}", yearString);
            return null;
        }
    }
}
