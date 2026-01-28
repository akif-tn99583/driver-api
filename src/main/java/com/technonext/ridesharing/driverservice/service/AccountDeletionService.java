package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.model.dto.response.DeletionEligibilityResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.DeletionReasonDTO;

import java.util.List;

public interface AccountDeletionService {
    DeletionEligibilityResponse checkDeletionEligibility() throws DriverException;

    List<DeletionReasonDTO> getDeletionReasons();
}
