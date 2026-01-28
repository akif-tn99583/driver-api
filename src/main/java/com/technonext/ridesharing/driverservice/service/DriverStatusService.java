package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.model.dto.response.AssignedVehicleResponse;

public interface DriverStatusService {

    /**
     * Fetches driver status details from external API and transforms the vehicle data
     * 
     * @param driverId the driver ID to fetch status for
     * @return AssignedVehicleResponse containing the transformed vehicle data
     */
    AssignedVehicleResponse getDriverStatusDetails(String driverId);
}
