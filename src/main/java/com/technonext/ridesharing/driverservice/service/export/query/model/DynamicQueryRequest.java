package com.technonext.ridesharing.driverservice.service.export.query.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request object for dynamic query execution.
 * <p>
 * Contains:
 * - Entity class to query
 * - Filters to apply (AND logic)
 * - Columns to validate (optional)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DynamicQueryRequest {

    /**
     * Fully qualified entity class name
     * Example: "com.technonext.ridesharing.driverservice.model.entity.Driver"
     */
    private String entityClassName;

    /**
     * List of filter conditions (combined with AND)
     * Empty list = no filters (fetch all)
     */
    @Builder.Default
    private List<FilterCriteria> filters = List.of();

    /**
     * Optional: Column names to validate
     * Used to check if requested CSV columns exist in entity
     * Null = skip validation
     */
    private List<String> columnsToValidate;

    /**
     * Factory method for simple queries with filters only
     */
    public static DynamicQueryRequest of(String entityClassName, List<FilterCriteria> filters) {
        return DynamicQueryRequest.builder()
                .entityClassName(entityClassName)
                .filters(filters)
                .build();
    }

    /**
     * Factory method for queries with column validation
     */
    public static DynamicQueryRequest withValidation(
            String entityClassName,
            List<FilterCriteria> filters,
            List<String> columnsToValidate) {
        return DynamicQueryRequest.builder()
                .entityClassName(entityClassName)
                .filters(filters)
                .columnsToValidate(columnsToValidate)
                .build();
    }
}