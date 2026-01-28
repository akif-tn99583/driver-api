package com.technonext.ridesharing.driverservice.controller;

import com.technonext.ridesharing.driverservice.constant.ApiRoutes;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.PaymentStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.BadRequestAlertException;
import com.technonext.ridesharing.driverservice.model.dto.internal.FinancialInstitutionDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.GeographicRegionDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.InstitutionBranchDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.PaymentMethodDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.ApiResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.base.MetaData;
import com.technonext.ridesharing.driverservice.service.PaymentService;
import com.technonext.ridesharing.driverservice.util.DateTimeUtils;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.technonext.ridesharing.driverservice.constant.ApiRoutes.API_VERSION_V1;

@RestController
@RequestMapping(API_VERSION_V1)
@Tag(name = "Driver Payment Management", description = "API endpoints to manage a driver's payment")
@RequiredArgsConstructor
public class PaymentController {
    private static final String ENTITY_NAME = "PAYMENT";

    private final PaymentService paymentService;

    @GetMapping(ApiRoutes.PaymentController.PAYMENT_METHODS_BY_COUNTRY)
    public ResponseEntity<ApiResponse<List<PaymentMethodDTO>>> getPaymentMethods(
            @RequestParam(required = false, defaultValue = "BD") String countryCode) {
        try {
            List<PaymentMethodDTO> methods = paymentService.getAvailablePaymentMethods(countryCode);
            return ResponseEntity.ok(
                    ApiResponse.<List<PaymentMethodDTO>>builder()
                            .status(PaymentStatusDictionary.PAYMENT_METHOD_FETCH_SUCCESS.getStatusCode())
                            .message(PaymentStatusDictionary.PAYMENT_METHOD_FETCH_SUCCESS.getMessage())
                            .data(methods)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (Exception ex) {
            throw new BadRequestAlertException(ex.getMessage(), ENTITY_NAME, "AC");
        }
    }

    @GetMapping(ApiRoutes.PaymentController.INSTITUTIONS_BY_COUNTRY)
    public ResponseEntity<ApiResponse<List<FinancialInstitutionDTO>>> getInstitutions(
            @RequestParam(required = false, defaultValue = "BD") String countryCode) {
        try {
            List<FinancialInstitutionDTO> financialInstitutions = paymentService.getFinancialInstitutions(countryCode);
            return ResponseEntity.ok(
                    ApiResponse.<List<FinancialInstitutionDTO>>builder()
                            .status(PaymentStatusDictionary.FINANCE_INSTITUTION_FETCH_SUCCESS.getStatusCode())
                            .message(PaymentStatusDictionary.FINANCE_INSTITUTION_FETCH_SUCCESS.getMessage())
                            .data(financialInstitutions)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (Exception ex) {
            throw new BadRequestAlertException(ex.getMessage(), ENTITY_NAME, "AC");
        }
    }

    @GetMapping(ApiRoutes.PaymentController.REGIONS_BY_COUNTRY)
    public ResponseEntity<ApiResponse<List<GeographicRegionDTO>>> getGeographicRegions(
            @RequestParam(required = false, defaultValue = "BD") String countryCode) {
        try {
            List<GeographicRegionDTO> geographicRegions = paymentService.getGeographicRegions(countryCode);
            return ResponseEntity.ok(
                    ApiResponse.<List<GeographicRegionDTO>>builder()
                            .status(PaymentStatusDictionary.GEOGRAPHIC_REGIONS_FETCH_SUCCESS.getStatusCode())
                            .message(PaymentStatusDictionary.GEOGRAPHIC_REGIONS_FETCH_SUCCESS.getMessage())
                            .data(geographicRegions)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (Exception ex) {
            throw new BadRequestAlertException(ex.getMessage(), ENTITY_NAME, "AC");
        }
    }

    @GetMapping(ApiRoutes.PaymentController.INSTITUTIONS_BRANCH_BY_COUNTRY)
    public ResponseEntity<ApiResponse<List<InstitutionBranchDTO>>> getInstitutionBranchesByRegion(
            @RequestParam(required = false) String institutionId,
            @RequestParam(required = false) String regionId
    ) {
        try {
            List<InstitutionBranchDTO> branches = paymentService.getBranchesByInstitutionAndRegion(institutionId, regionId);
            return ResponseEntity.ok(
                    ApiResponse.<List<InstitutionBranchDTO>>builder()
                            .status(PaymentStatusDictionary.INSTITUTION_BRANCHES_FETCH_SUCCESS.getStatusCode())
                            .message(PaymentStatusDictionary.INSTITUTION_BRANCHES_FETCH_SUCCESS.getMessage())
                            .data(branches)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (Exception ex) {
            throw new BadRequestAlertException(ex.getMessage(), ENTITY_NAME, "AC");
        }
    }
}