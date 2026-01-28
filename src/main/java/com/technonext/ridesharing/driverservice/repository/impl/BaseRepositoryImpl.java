package com.technonext.ridesharing.driverservice.repository.impl;

import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.EntityPathBase;
import com.querydsl.core.types.dsl.ComparableExpressionBase;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Generic Base Repository with Reusable Pagination and Query Utilities
 * <p>
 * This abstract class provides common database operations that can be reused
 * across all custom repository implementations.
 *
 * @param <T> Entity type
 * @param <Q> QueryDSL Q-class type
 */
@Log4j2
@RequiredArgsConstructor
public abstract class BaseRepositoryImpl<T, Q extends EntityPathBase<T>> {

    protected final JPAQueryFactory queryFactory;

    /**
     * Subclasses must provide the Q-class instance for the entity
     * Example: return QUser.user;
     */
    protected abstract Q getQEntity();

    /**
     * Subclasses must provide field mapping for dynamic sorting
     * Maps sort property names to QueryDSL expressions
     */
    protected abstract Map<String, ComparableExpressionBase<?>> getSortFieldMapping();

    /**
     * Get default ordering expression for the entity
     * Override this method to provide entity-specific default ordering
     */
    protected abstract ComparableExpressionBase<?> getDefaultOrderField();

    // ===================================================================
    // GENERIC PAGINATION UTILITIES
    // ===================================================================

    /**
     * Generic pagination method that works with any entity
     *
     * @param whereClause The predicate/condition for filtering
     * @param pageable Pagination information
     * @param orderByFunction Custom ordering function (optional)
     * @return Paginated result
     */
    protected Page<T> executePagedQuery(
            Predicate whereClause,
            Pageable pageable,
            Function<JPAQuery<T>, JPAQuery<T>> orderByFunction) {

        Q qEntity = getQEntity();

        // Build base query
        JPAQuery<T> query = queryFactory
                .selectFrom(qEntity)
                .where(whereClause);

        // Apply ordering (custom or default)
        if (orderByFunction != null) {
            query = orderByFunction.apply(query);
        } else {
            query = applyDefaultOrdering(query, pageable);
        }

        // Execute main query with pagination
        List<T> entities = query
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        // Execute count query
        Long total = queryFactory
                .select(qEntity.count())
                .from(qEntity)
                .where(whereClause)
                .fetchOne();

        return new PageImpl<>(entities, pageable, total != null ? total : 0L);
    }

    /**
     * Overloaded method with default ordering
     */
    protected Page<T> executePagedQuery(Predicate whereClause, Pageable pageable) {
        return executePagedQuery(whereClause, pageable, null);
    }

    /**
     * Generic method to execute non-paginated queries
     */
    protected List<T> executeQuery(
            Predicate whereClause,
            Function<JPAQuery<T>, JPAQuery<T>> orderByFunction) {

        Q qEntity = getQEntity();

        JPAQuery<T> query = queryFactory
                .selectFrom(qEntity)
                .where(whereClause);

        if (orderByFunction != null) {
            query = orderByFunction.apply(query);
        }

        return query.fetch();
    }

    /**
     * Generic method to execute non-paginated queries with default ordering
     */
    protected List<T> executeQuery(Predicate whereClause) {
        return executeQuery(whereClause, query -> query.orderBy(getDefaultOrderField().desc()));
    }

    /**
     * Generic count method
     */
    protected Long executeCountQuery(Predicate whereClause) {
        Q qEntity = getQEntity();

        return queryFactory
                .select(qEntity.count())
                .from(qEntity)
                .where(whereClause)
                .fetchOne();
    }

    /**
     * Generic exists method
     */
    protected boolean executeExistsQuery(Predicate whereClause) {
        Long count = executeCountQuery(whereClause);
        return count != null && count > 0;
    }

    // ===================================================================
    // ORDERING UTILITIES
    // ===================================================================

    /**
     * Apply ordering based on Pageable Sort or default
     */
    private JPAQuery<T> applyDefaultOrdering(JPAQuery<T> query, Pageable pageable) {
        if (pageable.getSort().isSorted()) {
            // Convert Spring Sort to QueryDSL OrderSpecifier
            for (Sort.Order order : pageable.getSort()) {
                OrderSpecifier<?> orderSpecifier = getOrderSpecifier(order);
                if (orderSpecifier != null) {
                    query.orderBy(orderSpecifier);
                }
            }
        } else {
            // Default ordering
            query.orderBy(getDefaultOrderField().desc());
        }
        return query;
    }

    /**
     * Convert Spring Sort.Order to QueryDSL OrderSpecifier
     */
    private OrderSpecifier<?> getOrderSpecifier(Sort.Order order) {
        String property = order.getProperty().toLowerCase();
        boolean ascending = order.isAscending();

        Map<String, ComparableExpressionBase<?>> fieldMapping = getSortFieldMapping();
        ComparableExpressionBase<?> field = fieldMapping.get(property);

        if (field != null) {
            return ascending ? field.asc() : field.desc();
        } else {
            log.warn("Unknown sort property: {} for entity {}, using default ordering",
                    property, getQEntity().getType().getSimpleName());
            return null;
        }
    }

    // ===================================================================
    // UTILITY METHODS FOR COMMON OPERATIONS
    // ===================================================================

    /**
     * Generic method to find by ID
     */
    protected T findById(String id, ComparableExpressionBase<String> idField) {
        Q qEntity = getQEntity();

        return queryFactory
                .selectFrom(qEntity)
                .where(idField.eq(id))
                .fetchOne();
    }

    /**
     * Generic method to find all with pagination
     */
    protected Page<T> findAllPaged(Pageable pageable) {
        return executePagedQuery(null, pageable);
    }

    /**
     * Generic method to find all
     */
    protected List<T> findAll() {
        return executeQuery(null);
    }

    /**
     * Generic method to count all
     */
    protected Long countAll() {
        return executeCountQuery(null);
    }

    /**
     * Safe method to get Long value from Tuple, handling null cases
     */
    protected Long longFromTuple(com.querydsl.core.Tuple tuple, com.querydsl.core.types.Expression<Long> expression) {
        Long value = tuple.get(expression);
        return value != null ? value : 0L;
    }

    /**
     * Safe method to build Map from Tuple results, handling null values
     */
    protected <K> Map<K, Long> mapFromTuples(
            List<com.querydsl.core.Tuple> tuples,
            com.querydsl.core.types.Expression<K> keyExpression,
            com.querydsl.core.types.Expression<Long> valueExpression) {

        return tuples.stream()
                .filter(tuple -> tuple.get(keyExpression) != null) // Filter out null keys
                .collect(java.util.stream.Collectors.toMap(
                        tuple -> tuple.get(keyExpression),
                        tuple -> longFromTuple(tuple, valueExpression), // Safe Long extraction
                        (existing, replacement) -> existing
                ));
    }

    // ===================================================================
    // BUILDER PATTERN UTILITIES
    // ===================================================================

    /**
     * Abstract query builder that can be extended for each entity
     */
    public abstract static class BaseQueryBuilder<T, Q extends EntityPathBase<T>, B extends BaseQueryBuilder<T, Q, B>> {
        protected final com.querydsl.core.BooleanBuilder whereClause = new com.querydsl.core.BooleanBuilder();

        /**
         * Self-returning method for fluent interface
         */
        protected abstract B self();

        /**
         * Build the final predicate
         */
        public com.querydsl.core.BooleanBuilder build() {
            return whereClause;
        }

        /**
         * Add custom predicate
         */
        public B where(Predicate predicate) {
            if (predicate != null) {
                whereClause.and(predicate);
            }
            return self();
        }

        /**
         * Add OR condition
         */
        public B or(Predicate predicate) {
            if (predicate != null) {
                whereClause.or(predicate);
            }
            return self();
        }
    }
}