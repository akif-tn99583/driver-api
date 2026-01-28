package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.service.IdGeneratorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.technonext.ridesharing.driverservice.repository.IdGeneratorRepository;

@Service
public class DatabaseIdGeneratorService implements IdGeneratorService {

    private final IdGeneratorRepository idGeneratorRepository;

    @Autowired
    public DatabaseIdGeneratorService(IdGeneratorRepository idGeneratorRepository) {
        this.idGeneratorRepository = idGeneratorRepository;
    }

    @Override
    public String generateDriverId() {
        Long nextId = idGeneratorRepository.getNextDriverSequenceValue();
        return String.format("DVR%04d", nextId);
    }

    @Override
    public String generateDriverRegistrationId() {
        Long nextId = idGeneratorRepository.getNextDriverRegistrationSequenceValue();
        return String.format("DVR_REG%04d", nextId);
    }

    @Override
    public String generateDriverRegistrationStepId() {
        Long nextId = idGeneratorRepository.getNextRegistrationStepSequenceValue();
        return String.format("STP%04d", nextId);
    }

    @Override
    public String generateDriverIdentityId() {
        Long nextId = idGeneratorRepository.getNextDriverIdentitySequenceValue();
        return String.format("IDN%04d", nextId);
    }

    @Override
    public String generateDriverAdditionalIdentityId() {
        Long nextId = idGeneratorRepository.getNextDriverAdditionalIdentitySequenceValue();
        return String.format("ADI%04d", nextId);
    }

    @Override
    public String generatePaymentMethodId() {
        Long nextId = idGeneratorRepository.getNextPaymentMethodSequenceValue();
        return String.format("PM%04d", nextId);
    }

    @Override
    public String generateFinancialInstitutionId() {
        Long nextId = idGeneratorRepository.getNextFinancialInstitutionSequenceValue();
        return String.format("FI%04d", nextId);
    }

    @Override
    public String generateBankBranchId() {
        Long nextId = idGeneratorRepository.getNextBankBranchSequenceValue();
        return String.format("BR%04d", nextId);
    }

    @Override
    public String generateGeographicRegionId() {
        Long nextId = idGeneratorRepository.getNextGeographicRegionSequenceValue();
        return String.format("GR%04d", nextId);
    }

    @Override
    public String generateDriverLicenseId() {
        Long nextId = idGeneratorRepository.getNextDriverLicenseSequenceValue();
        return String.format("LIC%04d", nextId);
    }
    
    @Override
    public String generatePayoutDestinationId() {
        Long nextId = idGeneratorRepository.getNextPayoutDestinationSequenceValue();
        return String.format("GR%04d", nextId);
    }
}