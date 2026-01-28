package com.technonext.ridesharing.driverservice.service;

public interface IdGeneratorService {

    String generateDriverId();

    String generateDriverRegistrationId();

    String generateDriverRegistrationStepId();

    String generateDriverIdentityId();

    String generateDriverLicenseId();

    String generateDriverAdditionalIdentityId();

    String generatePaymentMethodId();

    String generateFinancialInstitutionId();

    String generateBankBranchId();

    String generateGeographicRegionId();

    String generatePayoutDestinationId();
}
