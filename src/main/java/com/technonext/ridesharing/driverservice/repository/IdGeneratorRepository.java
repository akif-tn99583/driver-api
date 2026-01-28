package com.technonext.ridesharing.driverservice.repository;

public interface IdGeneratorRepository {
    Long getNextDriverSequenceValue();

    Long getNextDriverRegistrationSequenceValue();

    Long getNextRegistrationStepSequenceValue();

    Long getNextDriverIdentitySequenceValue();
    
    Long getNextDriverLicenseSequenceValue();

    Long getNextDriverAdditionalIdentitySequenceValue();

    Long getNextPaymentMethodSequenceValue();

    Long getNextFinancialInstitutionSequenceValue();

    Long getNextBankBranchSequenceValue();

    Long getNextGeographicRegionSequenceValue();

    Long getNextPayoutDestinationSequenceValue();
}
