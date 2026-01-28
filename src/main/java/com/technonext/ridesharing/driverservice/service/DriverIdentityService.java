package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.exception.DriverIdentityException;
import com.technonext.ridesharing.driverservice.model.dto.internal.DriverAdditionalIdentityDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.DriverIdentityDTO;
import com.technonext.ridesharing.driverservice.model.dto.request.IdentityVerificationRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverAdditionalIdentityResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverIdentityResponse;

import java.util.Optional;

public interface DriverIdentityService {

    DriverIdentityDTO createDriverIdentity(DriverIdentityDTO driverIdentityDTO);

    DriverAdditionalIdentityDTO createDriverAdditionalIdentity(DriverAdditionalIdentityDTO driverAdditionalIdentityDTO);

    Optional<DriverIdentityDTO> getDriverIdentityByDriverId(String currentDriverId);

    Optional<DriverAdditionalIdentityDTO> getDriverAdditionalIdentityByDriverId(String driverId);

    DriverIdentityResponse getDriverIdentities(String driverId) throws DriverException, DriverIdentityException;

    DriverAdditionalIdentityResponse getDriverAdditionalIdentities(String driverId) throws DriverException, DriverIdentityException;

    void verifyIdentity(IdentityVerificationRequest request) throws DriverException;

    void verifyAdditionalIdentity(IdentityVerificationRequest request) throws DriverException;

    Integer getNextVersionForDriver(String driverId);

    Integer getNextVersionForAdditionalIdentity(String driverId);

}
