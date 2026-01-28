package com.technonext.ridesharing.driverservice.model.dto.internal;

import lombok.Data;

@Data
public class FinancialInstitutionDTO {
    private String institutionId;
    private String institutionName;
    private String legalName;
    private String bicCode;
    private String nationalId;
    private String institutionType;
    private String institutionCategory;
    private String countryCode;
    private String primaryRegulator;
    private String licenseNumber;
    private String operationalStatus;
    private String riskRating;
    private Boolean supportsSwift;
    private String websiteUrl;
    private String supportEmail;
    private String supportPhone;
}