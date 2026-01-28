package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.exception.DriverIdentityException;
import com.technonext.ridesharing.driverservice.exception.DriverLicenseException;
import com.technonext.ridesharing.driverservice.model.dto.request.FinalVerificationRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.QuestionnaireAnswerResponse;

import java.util.List;

public interface DriverVerificationService {
    void finalVerifyDriver(FinalVerificationRequest request) throws DriverException, DriverIdentityException, DriverLicenseException;
    void saveVerificationAudit(String driverId, String verifiedBy, List<QuestionnaireAnswerResponse> responses);
}