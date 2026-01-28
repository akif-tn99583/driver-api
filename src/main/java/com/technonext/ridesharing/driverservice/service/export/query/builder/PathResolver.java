package com.technonext.ridesharing.driverservice.service.export.query.builder;

import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.EntityPathBase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Resolves field names to QueryDSL Path objects using reflection.
 * <p>
 * Example: "firstName" → QDriver.driver.firstName
 * <p>
 * Uses caching to avoid repeated reflection calls.
 */
@Slf4j
@Component
public class PathResolver {

    // Cache: "Driver.firstName" → Path object
    private final Map<String, Path<?>> pathCache = new HashMap<>();

    /**
     * Resolve a field name to a QueryDSL Path object.
     *
     * @param queryDslPath QueryDSL Q-class instance (e.g., QDriver.driver)
     * @param fieldName Field name (e.g., "firstName")
     * @return QueryDSL Path object
     * @throws FieldResolutionException if field not found
     */
    public Path<?> resolvePath(EntityPathBase<?> queryDslPath, String fieldName) {
        String cacheKey = buildCacheKey(queryDslPath, fieldName);

        // Check cache first
        Path<?> cachedPath = pathCache.get(cacheKey);
        if (cachedPath != null) {
            return cachedPath;
        }

        // Resolve using reflection
        Path<?> path = resolvePathByReflection(queryDslPath, fieldName);

        // Cache for future use
        pathCache.put(cacheKey, path);

        log.debug("Resolved path: {} → {}", fieldName, path.getClass().getSimpleName());
        return path;
    }

    /**
     * Resolve path using reflection on Q-class
     */
    private Path<?> resolvePathByReflection(EntityPathBase<?> queryDslPath, String fieldName) {
        try {
            // Get field from Q-class (e.g., QDriver.driver has public field "firstName")
            Field field = queryDslPath.getClass().getField(fieldName);
            field.setAccessible(true);

            Object pathObject = field.get(queryDslPath);

            if (!(pathObject instanceof Path)) {
                throw new FieldResolutionException(
                        String.format("Field '%s' exists but is not a QueryDSL Path", fieldName));
            }

            return (Path<?>) pathObject;

        } catch (NoSuchFieldException e) {
            throw new FieldResolutionException(
                    String.format("Field '%s' not found in QueryDSL class '%s'",
                            fieldName, queryDslPath.getClass().getSimpleName()), e);
        } catch (IllegalAccessException e) {
            throw new FieldResolutionException(
                    String.format("Cannot access field '%s' in QueryDSL class", fieldName), e);
        }
    }

    /**
     * Build cache key for path lookup
     */
    private String buildCacheKey(EntityPathBase<?> queryDslPath, String fieldName) {
        return queryDslPath.getClass().getSimpleName() + "." + fieldName;
    }

    /**
     * Clear the path cache (useful for testing)
     */
    public void clearCache() {
        pathCache.clear();
        log.debug("Path cache cleared");
    }

    /**
     * Get cache statistics for monitoring
     */
    public int getCacheSize() {
        return pathCache.size();
    }

    /**
     * Exception thrown when field resolution fails
     */
    public static class FieldResolutionException extends RuntimeException {
        public FieldResolutionException(String message) {
            super(message);
        }

        public FieldResolutionException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}