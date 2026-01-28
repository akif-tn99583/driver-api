package com.technonext.ridesharing.driverservice.model.dto.internal;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentMethodDTO {
    private String paymentMethodId;
    private String methodCode;
    private String methodName;
    private String methodType;
    private String methodCategory;
    private String countryCode;
    private String providerName;
    private String providerBic;
    private String regulatoryStatus;
    private String complianceLevel;
    private Boolean kycRequired;
    private Boolean amlMonitoring;
    private BigDecimal transactionLimitDaily;
    private BigDecimal transactionLimitMonthly;
    private String iconUrl;
    private Integer displayOrder;
    private Boolean isActive;
    private Boolean webhookSupport;
    private Boolean realTimeSettlement;
    private Integer settlementTimeHours;
}