package com.technonext.ridesharing.driverservice.service.export.query;

import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.EntityPathBase;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.technonext.ridesharing.driverservice.service.export.query.builder.PredicateBuilder;
import com.technonext.ridesharing.driverservice.service.export.query.model.DynamicQueryRequest;
import com.technonext.ridesharing.driverservice.service.export.query.model.FilterCriteria;
import com.technonext.ridesharing.driverservice.service.export.query.registry.EntityMetadata;
import com.technonext.ridesharing.driverservice.service.export.query.registry.EntityMetadataRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Main service for executing dynamic queries.
 * <p>
 * Orchestrates:
 * 1. Entity validation (via EntityMetadataRegistry)
 * 2. Field validation (via EntityMetadataRegistry)
 * 3. Predicate building (via PredicateBuilder)
 * 4. Query execution (via JPAQueryFactory)
 * <p>
 * This is the primary entry point for dynamic query execution.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DynamicQueryService {

    private final EntityMetadataRegistry entityRegistry;
    private final PredicateBuilder predicateBuilder;
    private final JPAQueryFactory queryFactory;

    /**
     * Execute a dynamic query and return entities.
     * <p>
     * Steps:
     * 1. Validate entity is registered
     * 2. Validate columns (if provided)
     * 3. Build WHERE predicates from filters
     * 4. Execute query
     * 5. Return results
     *
     * @param request Query request with entity, filters, columns
     * @param <T> Entity type
     * @return List of entities matching the filters
     * @throws EntityMetadataRegistry.UnsupportedEntityException if entity not registered
     * @throws EntityMetadataRegistry.InvalidFieldException if field not allowed
     * @throws PredicateBuilder.InvalidFilterException if filter is invalid
     */
    @Transactional(readOnly = true)
    public <T> List<T> executeQuery(DynamicQueryRequest request) {
        String entityClassName = request.getEntityClassName();

        log.info("Executing dynamic query: entity={}, filters={}, columns={}",
                entityClassName,
                request.getFilters().size(),
                request.getColumnsToValidate() != null ? request.getColumnsToValidate().size() : "none");

        // Step 1: Get entity metadata and validate entity is registered
        EntityMetadata metadata = entityRegistry.getMetadata(entityClassName);
        log.debug("Entity metadata retrieved: {}", metadata.getEntitySimpleName());

        // Step 2: Validate columns if provided
        if (request.getColumnsToValidate() != null && !request.getColumnsToValidate().isEmpty()) {
            entityRegistry.validateFields(entityClassName, request.getColumnsToValidate());
            log.debug("Validated {} columns", request.getColumnsToValidate().size());
        }

        // Step 3: Validate filter fields
        for (FilterCriteria filter : request.getFilters()) {
            entityRegistry.validateField(entityClassName, filter.getField());
        }
        log.debug("Validated {} filter fields", request.getFilters().size());

        // Step 4: Build predicates from filters
        EntityPathBase<?> queryDslPath = metadata.getQueryDslPath();
        Predicate wherePredicate = predicateBuilder.buildCombinedPredicate(
                queryDslPath,
                request.getFilters()
        );

        // Step 5: Execute query
        List<T> results = executeQueryInternal(queryDslPath, wherePredicate);

        log.info("Dynamic query executed successfully: entity={}, resultCount={}",
                metadata.getEntitySimpleName(), results.size());

        return results;
    }

    /**
     * Convenience method: Execute query with entity class name and filters only
     */
    public <T> List<T> executeQuery(String entityClassName, List<FilterCriteria> filters) {
        DynamicQueryRequest request = DynamicQueryRequest.of(entityClassName, filters);
        return executeQuery(request);
    }

    /**
     * Execute the actual QueryDSL query
     */
    @SuppressWarnings("unchecked")
    private <T> List<T> executeQueryInternal(EntityPathBase<?> queryDslPath, Predicate wherePredicate) {
        // Build query
        var query = queryFactory
                .selectFrom(queryDslPath);

        // Apply WHERE clause if filters exist
        if (wherePredicate != null) {
            query = query.where(wherePredicate);
        }

        // Execute and return
        List<T> results = (List<T>) query.fetch();

        log.debug("Query executed, fetched {} rows", results.size());
        return results;
    }

    /**
     * Count entities matching the filters (useful for progress tracking).
     *
     * @param request Query request
     * @return Count of matching entities
     */
    @Transactional(readOnly = true)
    public long count(DynamicQueryRequest request) {
        String entityClassName = request.getEntityClassName();

        log.debug("Counting entities: entity={}, filters={}",
                entityClassName, request.getFilters().size());

        // Get entity metadata
        EntityMetadata metadata = entityRegistry.getMetadata(entityClassName);

        // Validate filter fields
        for (FilterCriteria filter : request.getFilters()) {
            entityRegistry.validateField(entityClassName, filter.getField());
        }

        // Build predicates
        EntityPathBase<?> queryDslPath = metadata.getQueryDslPath();
        Predicate wherePredicate = predicateBuilder.buildCombinedPredicate(
                queryDslPath,
                request.getFilters()
        );

        // Execute count query
        var countQuery = queryFactory
                .selectFrom(queryDslPath);

        if (wherePredicate != null) {
            countQuery = countQuery.where(wherePredicate);
        }

        long count = countQuery.fetchCount();

        log.debug("Count query executed: entity={}, count={}",
                metadata.getEntitySimpleName(), count);

        return count;
    }

    /**
     * Validate a query request without executing it.
     * Useful for pre-validation before queuing export jobs.
     *
     * @param request Query request
     * @throws EntityMetadataRegistry.UnsupportedEntityException if entity not registered
     * @throws EntityMetadataRegistry.InvalidFieldException if field not allowed
     */
    public void validateRequest(DynamicQueryRequest request) {
        String entityClassName = request.getEntityClassName();

        log.debug("Validating query request: entity={}", entityClassName);

        // Validate entity is registered
        EntityMetadata metadata = entityRegistry.getMetadata(entityClassName);

        // Validate columns
        if (request.getColumnsToValidate() != null) {
            entityRegistry.validateFields(entityClassName, request.getColumnsToValidate());
        }

        // Validate filter fields
        for (FilterCriteria filter : request.getFilters()) {
            entityRegistry.validateField(entityClassName, filter.getField());
        }

        log.debug("Query request validated successfully: entity={}",
                metadata.getEntitySimpleName());
    }
}