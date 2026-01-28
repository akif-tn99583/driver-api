package com.technonext.ridesharing.driverservice.annotation;

import com.technonext.ridesharing.driverservice.model.enums.RateLimitType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to apply rate limiting to authentication methods.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {
    /**
     * Rate limit key types to enforce
     */
    RateLimitType[] types();

    /**
     * Maximum allowed requests within the time window
     */
    int maxRequests() default 5;

    /**
     * Time window in seconds
     */
    int timeWindowSeconds() default 600;

    /**
     * Cooldown period in seconds after limit is breached
     */
    int cooldownSeconds() default 300;
}

