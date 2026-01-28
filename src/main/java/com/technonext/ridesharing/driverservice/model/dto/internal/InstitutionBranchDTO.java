package com.technonext.ridesharing.driverservice.model.dto.internal;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class InstitutionBranchDTO {
    private String branchId;
    private String institutionId;
    private String regionId;
    private String branchName;
    private String branchCode;
    private String branchType;
    private String bicCode;
    private String routingNumber;
    private String clearingCode;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String postalCode;
    private String regionSubdivision;
    private String phoneNumber;
    private String emailAddress;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Boolean isActive;
}
