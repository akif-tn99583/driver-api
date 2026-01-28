package com.technonext.ridesharing.driverservice.service.export.query.model;

/**
 * Supported filter operators for dynamic queries.
 * MVP: EQUALS, IN, IS_NULL only
 * Future: GT, LT, BETWEEN, CONTAINS, etc.
 */
public enum FilterOperator {

    /**
     * Exact match: field = value
     * Example: status = 'ACTIVE'
     */
    EQUALS,

    /**
     * Multiple values: field IN (value1, value2, ...)
     * Example: city IN ('Dhaka', 'Chittagong')
     */
    IN,

    /**
     * Null check: field IS NULL
     * Example: deletedAt IS NULL
     */
    IS_NULL,

    /**
     * Not null check: field IS NOT NULL
     * Example: phoneNumber IS NOT NULL
     */
    IS_NOT_NULL

    // Future operators (commented for now):
    // GREATER_THAN, LESS_THAN, BETWEEN, CONTAINS, STARTS_WITH, ENDS_WITH
}