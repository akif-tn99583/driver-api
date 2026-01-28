package com.technonext.ridesharing.driverservice.service.export.query.registry;

import com.querydsl.core.types.dsl.EntityPathBase;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * Metadata for a registered entity that can be queried dynamically.
 * <p>
 * Stores:
 * - Entity class reference
 * - QueryDSL Q-class instance
 * - Allowed fields (whitelist for security)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntityMetadata {

    /**
     * Entity class (e.g., Driver.class)
     */
    private Class<?> entityClass;

    /**
     * QueryDSL Q-class instance (e.g., QDriver.driver)
     * Used for building type-safe queries
     */
    private EntityPathBase<?> queryDslPath;

    /**
     * Whitelisted field names that can be queried/exported
     * Empty set = all fields allowed
     * Non-empty = only these fields allowed
     */
    @Builder.Default
    private Set<String> allowedFields = Set.of();

    /**
     * Check if a field is allowed for this entity
     */
    public boolean isFieldAllowed(String fieldName) {
        // If whitelist is empty, all fields are allowed
        if (allowedFields.isEmpty()) {
            return true;
        }
        return allowedFields.contains(fieldName);
    }

    /**
     * Get entity simple name (e.g., "Driver")
     */
    public String getEntitySimpleName() {
        return entityClass.getSimpleName();
    }

    /**
     * Get fully qualified class name
     */
    public String getEntityClassName() {
        return entityClass.getName();
    }
}