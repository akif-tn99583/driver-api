package com.technonext.ridesharing.driverservice.service.export.query.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a single filter condition for dynamic queries.
 * <p>
 * Example:
 * - field: "status"
 * - operator: EQUALS
 * - value: "ACTIVE"
 * <p>
 * Serializable to/from JSON for Redis and Kafka storage.
 */
@Data
@Builder
@NoArgsConstructor
//@AllArgsConstructor
public class FilterCriteria {

    /**
     * Field name to filter on (e.g., "status", "city", "rating")
     * Must match entity field name exactly
     */
    private String field;

    /**
     * Comparison operator
     */
    private FilterOperator operator;

    /**
     * Value to compare against.
     * Type depends on operator:
     * - EQUALS: Single value (String, Number, Enum, etc.)
     * - IN: List of values
     * - IS_NULL/IS_NOT_NULL: null (ignored)
     */
    private Object value;

    /**
     * Factory method for EQUALS filters
     */
    public static FilterCriteria equals(String field, Object value) {
        return FilterCriteria.builder()
                .field(field)
                .operator(FilterOperator.EQUALS)
                .value(value)
                .build();
    }

    /**
     * Factory method for IN filters
     */
    public static FilterCriteria in(String field, Object... values) {
        return FilterCriteria.builder()
                .field(field)
                .operator(FilterOperator.IN)
                .value(values)
                .build();
    }

    /**
     * Factory method for IS_NULL filters
     */
    public static FilterCriteria isNull(String field) {
        return FilterCriteria.builder()
                .field(field)
                .operator(FilterOperator.IS_NULL)
                .value(null)
                .build();
    }

    /**
     * Factory method for IS_NOT_NULL filters
     */
    public static FilterCriteria isNotNull(String field) {
        return FilterCriteria.builder()
                .field(field)
                .operator(FilterOperator.IS_NOT_NULL)
                .value(null)
                .build();
    }

    /**
     * JSON constructor for deserialization
     */
    @JsonCreator
    public FilterCriteria(
            @JsonProperty("field") String field,
            @JsonProperty("operator") FilterOperator operator,
            @JsonProperty("value") Object value) {
        this.field = field;
        this.operator = operator;
        this.value = value;
    }
}