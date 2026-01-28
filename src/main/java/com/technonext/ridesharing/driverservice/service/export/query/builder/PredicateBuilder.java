package com.technonext.ridesharing.driverservice.service.export.query.builder;

import com.querydsl.core.types.Path;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.*;
import com.technonext.ridesharing.driverservice.service.export.query.model.FilterCriteria;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Builds QueryDSL predicates from FilterCriteria.
 * <p>
 * Converts filter conditions to type-safe WHERE clauses.
 * Supports: EQUALS, IN, IS_NULL, IS_NOT_NULL
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PredicateBuilder {

    private final PathResolver pathResolver;

    /**
     * Build a single predicate from FilterCriteria.
     *
     * @param queryDslPath QueryDSL Q-class instance
     * @param filter Filter criteria
     * @return QueryDSL Predicate
     */
    public Predicate buildPredicate(EntityPathBase<?> queryDslPath, FilterCriteria filter) {
        // Resolve field name to Path object
        Path<?> path = pathResolver.resolvePath(queryDslPath, filter.getField());

        // Build predicate based on operator
        return switch (filter.getOperator()) {
            case EQUALS -> buildEqualsPredicate(path, filter.getValue());
            case IN -> buildInPredicate(path, filter.getValue());
            case IS_NULL -> buildIsNullPredicate(path);
            case IS_NOT_NULL -> buildIsNotNullPredicate(path);
        };
    }

    /**
     * Build combined predicate from multiple filters using AND logic.
     *
     * @param queryDslPath QueryDSL Q-class instance
     * @param filters List of filter criteria
     * @return Combined predicate (null if no filters)
     */
    public Predicate buildCombinedPredicate(EntityPathBase<?> queryDslPath, List<FilterCriteria> filters) {
        if (filters == null || filters.isEmpty()) {
            return null; // No filters = no WHERE clause
        }

        // Build individual predicates
        List<Predicate> predicates = filters.stream()
                .map(filter -> buildPredicate(queryDslPath, filter))
                .toList();

        // Combine with AND
        BooleanExpression combined = Expressions.asBoolean(true).isTrue(); // Start with TRUE
        for (Predicate predicate : predicates) {
            combined = combined.and(predicate);
        }

        log.debug("Built combined predicate with {} filters", filters.size());
        return combined;
    }

    // ==================== Individual Predicate Builders ====================

    /**
     * Build EQUALS predicate: field = value
     */
    private Predicate buildEqualsPredicate(Path<?> path, Object value) {
        if (value == null) {
            throw new InvalidFilterException("EQUALS operator requires a non-null value");
        }

        // Type-specific handling
        if (path instanceof StringPath stringPath) {
            return stringPath.eq(value.toString());
        } else if (path instanceof NumberPath numberPath) {
            return numberPath.eq((Number) value);
        } else if (path instanceof BooleanPath booleanPath) {
            return booleanPath.eq((Boolean) value);
        } else if (path instanceof EnumPath enumPath) {
            return enumPath.eq((Enum) convertToEnum(value, enumPath.getType()));
        } else if (path instanceof ComparablePath comparablePath) {
            return comparablePath.eq((Comparable) value);
        } else {
            // Generic fallback
            return Expressions.predicate(
                    com.querydsl.core.types.Ops.EQ,
                    path,
                    Expressions.constant(value)
            );
        }
    }

    /**
     * Build IN predicate: field IN (value1, value2, ...)
     */
    private Predicate buildInPredicate(Path<?> path, Object value) {
        Collection<?> values = convertToCollection(value);

        if (values.isEmpty()) {
            throw new InvalidFilterException("IN operator requires at least one value");
        }

        // Type-specific handling
        if (path instanceof StringPath stringPath) {
            return stringPath.in(values.stream().map(Object::toString).toList());
        } else if (path instanceof NumberPath numberPath) {
            return numberPath.in((Collection<? extends Number>) values);
        } else if (path instanceof EnumPath enumPath) {
            List<Enum> enums = values.stream()
                    .map(v -> convertToEnum(v, enumPath.getType()))
                    .toList();
            return enumPath.in(enums);
        } else if (path instanceof ComparablePath comparablePath) {
            return comparablePath.in((Collection<? extends Comparable>) values);
        } else {
            throw new InvalidFilterException(
                    "IN operator not supported for path type: " + path.getClass().getSimpleName());
        }
    }

    /**
     * Build IS_NULL predicate: field IS NULL
     */
    private Predicate buildIsNullPredicate(Path<?> path) {
        if (path instanceof SimpleExpression simpleExpression) {
            return simpleExpression.isNull();
        } else {
            return Expressions.predicate(com.querydsl.core.types.Ops.IS_NULL, path);
        }
    }

    /**
     * Build IS_NOT_NULL predicate: field IS NOT NULL
     */
    private Predicate buildIsNotNullPredicate(Path<?> path) {
        if (path instanceof SimpleExpression simpleExpression) {
            return simpleExpression.isNotNull();
        } else {
            return Expressions.predicate(com.querydsl.core.types.Ops.IS_NOT_NULL, path);
        }
    }

    // ==================== Helper Methods ====================

    /**
     * Convert value to Collection for IN operator
     */
    private Collection<?> convertToCollection(Object value) {
        if (value instanceof Collection) {
            return (Collection<?>) value;
        } else if (value instanceof Object[]) {
            return Arrays.asList((Object[]) value);
        } else {
            throw new InvalidFilterException(
                    "IN operator requires a Collection or Array, got: " + value.getClass().getName());
        }
    }

    /**
     * Convert value to Enum
     */
    private Enum convertToEnum(Object value, Class<?> enumClass) {
        if (value instanceof Enum) {
            return (Enum) value;
        }

        String enumName = value.toString();
        try {
            return Enum.valueOf((Class<Enum>) enumClass, enumName);
        } catch (IllegalArgumentException e) {
            throw new InvalidFilterException(
                    String.format("Invalid enum value '%s' for type %s",
                            enumName, enumClass.getSimpleName()), e);
        }
    }

    /**
     * Exception thrown when filter is invalid
     */
    public static class InvalidFilterException extends RuntimeException {
        public InvalidFilterException(String message) {
            super(message);
        }

        public InvalidFilterException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}