package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.exception.DriverLicenseException;
import com.technonext.ridesharing.driverservice.model.dto.internal.DriverLicenseDTO;
import com.technonext.ridesharing.driverservice.model.dto.request.LicenseVerificationRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverLicenseResponse;

import java.util.Optional;

public interface DriverLicenseService {
    DriverLicenseDTO createDriverLicense(DriverLicenseDTO driverLicenseDTO);
    Optional<DriverLicenseDTO> getDriverLicenseByDriverId(String currentDriverId);

    /**
     * Updates an existing driver license
     *
     * @param driverLicenseDTO The updated driver license data
     * @return The updated driver license
     * @throws DriverLicenseException if update fails
     */
    DriverLicenseDTO updateDriverLicense(DriverLicenseDTO driverLicenseDTO) throws DriverLicenseException;

    DriverLicenseResponse getDriverLicenses(String driverId) throws DriverException, DriverLicenseException;

    void verifyLicense(LicenseVerificationRequest request) throws DriverException;

    Integer getNextVersionForDriverLicense(String driverId);
}
