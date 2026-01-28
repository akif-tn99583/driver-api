package com.technonext.ridesharing.driverservice.annotation;

// Create a custom annotation with more relevant naming

import com.fasterxml.jackson.annotation.JacksonAnnotation;

import java.lang.annotation.*;

@Documented
@Target({ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotation
public @interface JsonDevOnly {
}  // Better name reflecting its dev-only visibility
