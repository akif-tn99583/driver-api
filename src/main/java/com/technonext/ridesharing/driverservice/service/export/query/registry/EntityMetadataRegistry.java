package com.technonext.ridesharing.driverservice.service.export.query.registry;

import com.querydsl.core.types.dsl.EntityPathBase;
import com.technonext.ridesharing.driverservice.model.entity.Driver;
import com.technonext.ridesharing.driverservice.model.entity.QDriver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Registry for entities that support dynamic querying.
 * <p>
 * Responsibilities:
 * - Register entities with their QueryDSL Q-classes
 * - Validate entity class names
 * - Provide entity metadata for query building
 * - Security: Only registered entities can be queried
 */
@Slf4j
@Component
public class EntityMetadataRegistry {

    private final Map<String, EntityMetadata> registry = new HashMap<>();

    /**
     * Initialize registry with supported entities.
     * Add new entities here as needed.
     */
    @PostConstruct
    public void initialize() {
        log.info("Initializing EntityMetadataRegistry...");

        // Register Driver entity
        registerDriver();

        // TODO: Register other entities as needed
        // registerVehicle();
        // registerTrip();

        log.info("EntityMetadataRegistry initialized with {} entities", registry.size());
    }

    /**
     * Register Driver entity with all fields allowed
     */
    private void registerDriver() {
        EntityMetadata metadata = EntityMetadata.builder()
                .entityClass(Driver.class)
                .queryDslPath(QDriver.driver)
                .allowedFields(Set.of()) // Empty = all fields allowed
                .build();

        register(metadata);
        log.info("Registered entity: {}", Driver.class.getName());
    }

    /**
     * Register an entity in the registry
     */
    private void register(EntityMetadata metadata) {
        String className = metadata.getEntityClassName();
        registry.put(className, metadata);
    }

    /**
     * Get metadata for an entity by fully qualified class name.
     *
     * @param className Fully qualified class name
     * @return EntityMetadata
     * @throws UnsupportedEntityException if entity not registered
     */
    public EntityMetadata getMetadata(String className) {
        EntityMetadata metadata = registry.get(className);

        if (metadata == null) {
            throw new UnsupportedEntityException(
                    "Entity not registered for dynamic queries: " + className);
        }

        return metadata;
    }

    /**
     * Check if an entity is registered
     */
    public boolean isRegistered(String className) {
        return registry.containsKey(className);
    }

    /**
     * Get QueryDSL path for an entity
     */
    public EntityPathBase<?> getQueryDslPath(String className) {
        return getMetadata(className).getQueryDslPath();
    }

    /**
     * Validate that a field is allowed for an entity
     *
     * @param className Entity class name
     * @param fieldName Field name
     * @throws InvalidFieldException if field not allowed
     */
    public void validateField(String className, String fieldName) {
        EntityMetadata metadata = getMetadata(className);

        if (!metadata.isFieldAllowed(fieldName)) {
            throw new InvalidFieldException(
                    String.format("Field '%s' is not allowed for entity '%s'",
                            fieldName, metadata.getEntitySimpleName()));
        }
    }

    /**
     * Validate multiple fields at once
     */
    public void validateFields(String className, Iterable<String> fieldNames) {
        for (String fieldName : fieldNames) {
            validateField(className, fieldName);
        }
    }

    /**
     * Exception thrown when entity is not registered
     */
    public static class UnsupportedEntityException extends RuntimeException {
        public UnsupportedEntityException(String message) {
            super(message);
        }
    }

    /**
     * Exception thrown when field is not allowed
     */
    public static class InvalidFieldException extends RuntimeException {
        public InvalidFieldException(String message) {
            super(message);
        }
    }
}