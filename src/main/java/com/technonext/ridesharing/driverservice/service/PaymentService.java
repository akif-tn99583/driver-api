package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.model.dto.internal.FinancialInstitutionDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.GeographicRegionDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.InstitutionBranchDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.PaymentMethodDTO;
import lombok.NonNull;

import java.util.List;

public interface PaymentService {
    List<PaymentMethodDTO> getAvailablePaymentMethods(@NonNull String countryCode);

    List<FinancialInstitutionDTO> getFinancialInstitutions(@NonNull String countryCode);

    List<GeographicRegionDTO> getGeographicRegions(@NonNull String countryCode);

    List<InstitutionBranchDTO> getBranchesByInstitutionAndRegion(String institutionId, String regionId);
}
