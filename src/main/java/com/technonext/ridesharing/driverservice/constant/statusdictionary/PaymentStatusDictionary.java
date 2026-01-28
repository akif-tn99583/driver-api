package com.technonext.ridesharing.driverservice.constant.statusdictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Payment-related status codes and messages.
 */
@Getter
@RequiredArgsConstructor
public enum PaymentStatusDictionary {

    // Success code and messages
    PAYMENT_METHOD_FETCH_SUCCESS(       "101-006-0001-0", "Payment method fetched successfully"),
    FINANCE_INSTITUTION_FETCH_SUCCESS(  "101-006-0002-0", "Financial institution fetched successfully"),
    GEOGRAPHIC_REGIONS_FETCH_SUCCESS(   "101-006-0003-0", "Geographic regions fetched successfully"),
    INSTITUTION_BRANCHES_FETCH_SUCCESS( "101-006-0004-0", "Institution branches fetched successfully"),

    // Error code & messages
    PAYMENT_METHOD_NOT_FOUND(           "101-006-6001-1", "Payment method not found"),
    VALIDATION_ERROR(                   "101-006-6002-1", "Validation Failed");

    private final String statusCode;
    private final String message;
}