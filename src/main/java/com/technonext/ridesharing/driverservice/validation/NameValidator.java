package com.technonext.ridesharing.driverservice.validation;

import com.technonext.ridesharing.driverservice.annotation.ValidName;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class NameValidator implements ConstraintValidator<ValidName, String> {

    private int min;
    private int max;

    private static final String NAME_PATTERN = "^[a-zA-Z\\s.'-]+$";

    @Override
    public void initialize(ValidName constraintAnnotation) {
        this.min = constraintAnnotation.min();
        this.max = constraintAnnotation.max();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        String trimmed = value.trim();
        return trimmed.length() >= min &&
            trimmed.length() <= max &&
            trimmed.matches(NAME_PATTERN);
    }
}
