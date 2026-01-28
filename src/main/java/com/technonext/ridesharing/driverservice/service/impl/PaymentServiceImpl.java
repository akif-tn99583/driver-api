package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.model.dto.internal.FinancialInstitutionDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.GeographicRegionDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.InstitutionBranchDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.PaymentMethodDTO;
import com.technonext.ridesharing.driverservice.model.entity.PaymentMethod;
import com.technonext.ridesharing.driverservice.model.mapper.FinancialInstitutionMapper;
import com.technonext.ridesharing.driverservice.model.mapper.GeographicRegionMapper;
import com.technonext.ridesharing.driverservice.model.mapper.InstitutionBranchMapper;
import com.technonext.ridesharing.driverservice.model.mapper.PaymentMethodMapper;
import com.technonext.ridesharing.driverservice.repository.FinancialInstitutionRepository;
import com.technonext.ridesharing.driverservice.repository.GeographicRegionRepository;
import com.technonext.ridesharing.driverservice.repository.InstitutionBranchRepository;
import com.technonext.ridesharing.driverservice.repository.PaymentMethodRepository;
import com.technonext.ridesharing.driverservice.service.PaymentService;
import jakarta.transaction.Transactional;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
@Log4j2
public class PaymentServiceImpl implements PaymentService {

    private final PaymentMethodRepository paymentMethodRepository;
    private final PaymentMethodMapper paymentMethodMapper;

    private final FinancialInstitutionRepository financialInstitutionRepository;
    private final FinancialInstitutionMapper financialInstitutionMapper;

    private final GeographicRegionRepository geographicRegionRepository;
    private final GeographicRegionMapper geographicRegionMapper;

    private final InstitutionBranchRepository institutionBranchRepository;
    private final InstitutionBranchMapper institutionBranchMapper;

    @Override
    public List<PaymentMethodDTO> getAvailablePaymentMethods(@NonNull String countryCode) {
        log.info("Fetching available payment methods for countryCode={}", countryCode);

        List<PaymentMethod> paymentMethods = paymentMethodRepository.findAllByCountryCodeAndIsActive(countryCode, true);

        return paymentMethods.stream()
                .map(paymentMethodMapper::toPaymentMethodDTO)
                .toList();
    }


    @Override
    public List<FinancialInstitutionDTO> getFinancialInstitutions(@NonNull String countryCode) {
        return financialInstitutionRepository.findAllByCountryCode(countryCode).stream().map(financialInstitutionMapper::toFinancialInstitutionDto).toList();
    }

    @Override
    public List<GeographicRegionDTO> getGeographicRegions(@NonNull String countryCode) {
        return geographicRegionRepository.findByCountryCodeAndIsActiveTrueOrderByRegionNameAsc(countryCode).stream().map(geographicRegionMapper::toDTO).toList();
    }

    @Override
    public List<InstitutionBranchDTO> getBranchesByInstitutionAndRegion(String institutionId, String regionId) {
        return institutionBranchRepository.findByInstitutionIdAndRegionIdAndIsActiveTrueOrderByBranchNameAsc(institutionId, regionId).stream().map(institutionBranchMapper::toDto).toList();
    }
}