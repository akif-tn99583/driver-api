package com.technonext.ridesharing.driverservice.validation;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber.PhoneNumber;
import com.technonext.ridesharing.driverservice.annotation.ValidMobileNumber;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class MobileNumberValidator implements ConstraintValidator<ValidMobileNumber, String> {

    private final PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();
    private String defaultRegion;
    private boolean allowNull;

    @Override
    public void initialize(ValidMobileNumber constraintAnnotation) {
        this.defaultRegion = constraintAnnotation.defaultRegion();
        this.allowNull = constraintAnnotation.allowNull();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Handle null values based on allowNull parameter
        if (value == null) {
            return allowNull;
        }

        // Trim and clean the mobile number input
        value = trimMobileNumber(value);

        // Still reject empty/blank strings after trimming
        if (value.isEmpty()) {
            return false;
        }

        try {
            // Check if the number starts with '+' (has country code)
            if (!value.startsWith("+")) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                                "Mobile number must include country code (e.g., +880 for Bangladesh)")
                        .addConstraintViolation();
                return false;
            }

            // Parse and validate the phone number
            PhoneNumber number = phoneUtil.parse(value, defaultRegion);

            // Check if the region is country-specific (reject international/satellite numbers)
            String detectedRegion = phoneUtil.getRegionCodeForNumber(number);
            if (!isCountrySpecificRegion(detectedRegion)) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                                "Only country-specific mobile numbers are allowed. Satellite and international service numbers are not supported.")
                        .addConstraintViolation();
                return false;
            }

            if (!phoneUtil.isValidNumberForRegion(number, defaultRegion)) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                                "Invalid mobile number format. Please check the country code and number.")
                        .addConstraintViolation();
                return false;
            }

            return true;
        } catch (NumberParseException e) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                            "Invalid mobile number format. Please include a valid country code.")
                    .addConstraintViolation();
            return false;
        }
    }

    /**
     * Trims and cleans the mobile number by removing spaces, dashes, parentheses.
     */
    private String trimMobileNumber(String mobileNumber) {
        return mobileNumber.trim()
                .replaceAll("\\s+", "")
                .replaceAll("-", "")
                .replaceAll("\\(", "")
                .replaceAll("\\)", "");
    }


    /**
     * Checks if the region code represents a country-specific region.
     * Returns false for international services, satellite numbers, and unknown regions.
     */
    private boolean isCountrySpecificRegion(String regionCode) {
        if (regionCode == null) {
            return false;
        }

        // Reject international/non-geographical regions
        switch (regionCode) {
            case "001": // World/International (satellite, international services)
            case "ZZ":  // Unknown region
                return false;
            default:
                // Accept all other region codes as they represent actual countries/territories
                return true;
        }
    }
}