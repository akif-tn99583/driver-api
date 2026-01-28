package com.technonext.ridesharing.driverservice.util.csv;

/**
 * Exception thrown when CSV generation fails.
 * Fail-fast approach - any error during generation throws this exception.
 */
public class CsvGenerationException extends RuntimeException {

    public CsvGenerationException(String message) {
        super(message);
    }

    public CsvGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}