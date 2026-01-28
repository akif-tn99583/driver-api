package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.exception.PayoutDestinationException;
import com.technonext.ridesharing.driverservice.exception.ValidationException;
import com.technonext.ridesharing.driverservice.model.dto.internal.PayoutDestinationDTO;
import com.technonext.ridesharing.driverservice.model.dto.request.PayoutDestinationRequest;

public interface PayoutDestinationService {

    PayoutDestinationDTO addPayoutDestination(PayoutDestinationRequest request) throws PayoutDestinationException, ValidationException;
}
