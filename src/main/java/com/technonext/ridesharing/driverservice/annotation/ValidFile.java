package com.technonext.ridesharing.driverservice.annotation;

import com.technonext.ridesharing.driverservice.model.enums.FileType;
import com.technonext.ridesharing.driverservice.validation.ValidFileValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidFileValidator.class)
@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidFile {
    String message() default "Invalid file";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /**
     * Allowed file types
     */
    FileType[] allowedTypes() default {FileType.JPG, FileType.PNG, FileType.HEIC, FileType.HEIF};

    /**
     * Maximum file size in bytes
     * Default: 10MB
     */
    long maxSizeBytes() default 10 * 1024 * 1024;

    /**
     * Whether the file is required
     */
    boolean required() default true;

    /**
     * Whether to check for malicious content
     */
    boolean checkMalicious() default false;
}