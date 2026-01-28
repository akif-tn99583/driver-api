package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.model.dto.request.SetDriverPreferredAddressRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.PreferredAddressResponse;

import java.util.List;

public interface PreferredAddressService {
    
    /**
     * Set driver preferred address
     * 
     * @param driverId the driver ID
     * @param request the request containing address ID
     * @return the preferred address response
     * @throws DriverException if driver not found or address not found
     */
    PreferredAddressResponse setDriverPreferredAddress(String driverId, SetDriverPreferredAddressRequest request) throws DriverException;
    
    /**
     * Reset driver preferred address
     * 
     * @param driverId the driver ID
     * @throws DriverException if driver not found
     */
    void resetDriverPreferredAddress(String driverId) throws DriverException;
    
    /**
     * Get driver's active preferred address
     * 
     * @param driverId the driver ID
     * @return the preferred address response or null if not found
     * @throws DriverException if driver not found
     */
    PreferredAddressResponse getDriverPreferredAddress(String driverId) throws DriverException;

}
