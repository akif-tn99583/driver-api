package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.exception.PayoutDestinationException;
import com.technonext.ridesharing.driverservice.exception.RegistrationException;
import com.technonext.ridesharing.driverservice.exception.ValidationException;
import com.technonext.ridesharing.driverservice.model.dto.internal.PayoutDestinationDTO;
import com.technonext.ridesharing.driverservice.model.dto.request.DriverAdditionalIdentityRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.DriverIdentityRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.DriverLicenseRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.PayoutDestinationRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.RegistrationRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverRegistrationDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.RegistrationStepUpdateResponse;
import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;

public interface RegistrationService {

    DriverRegistrationDTO startRegistration(@Valid RegistrationRequest request) throws RegistrationException;

    void uploadProfilePicture(MultipartFile file) throws RegistrationException, DriverException;

    void storeIdentityInfo(@Valid DriverIdentityRequest request, MultipartFile identityFrontImage, MultipartFile identityBackImage) throws RegistrationException, DriverException;

    void storeLicenseInfo(@Valid DriverLicenseRequest request, MultipartFile licenseFrontImage, MultipartFile licenseBackImage) throws RegistrationException, DriverException;

    PayoutDestinationDTO addPayoutDestination(@Valid PayoutDestinationRequest request) throws PayoutDestinationException;

    void storeAdditionalIdentityInfo(@Valid DriverAdditionalIdentityRequest request, MultipartFile identityFrontImage, MultipartFile identityBackImage) throws RegistrationException, DriverException;

    RegistrationStepUpdateResponse updateRegistrationStep(int stepOrder) throws RegistrationException, DriverException;
}