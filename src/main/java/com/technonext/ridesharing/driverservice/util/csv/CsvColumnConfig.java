package com.technonext.ridesharing.driverservice.util.csv;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.function.Function;

/**
 * Configuration for a CSV column defining how to extract and format data.
 *
 * @param <T> The entity/DTO type being exported
 */
@Getter
@Builder
@AllArgsConstructor
public class CsvColumnConfig<T> {

    /**
     * Field name in the entity (e.g., "firstName")
     */
    private final String fieldName;

    /**
     * Header name in the CSV (e.g., "First Name")
     */
    private final String headerName;

    /**
     * Optional custom value extractor function.
     * If null, reflection will be used to extract the field value.
     */
    private final Function<T, String> valueExtractor;

    /**
     * Create a simple column config with a field name and header.
     * Uses reflection for value extraction.
     */
    public static <T> CsvColumnConfig<T> of(String fieldName, String headerName) {
        return CsvColumnConfig.<T>builder()
                .fieldName(fieldName)
                .headerName(headerName)
                .valueExtractor(null)
                .build();
    }

    /**
     * Create a column config with a custom value extractor.
     * Useful for complex formatting or nested field access.
     * <p>
     * Example:
     * CsvColumnConfig.of("fullName", "Full Name",
     *     driver -> driver.getFirstName() + "" + driver.getLastName())
     */
    public static <T> CsvColumnConfig<T> of(String fieldName, String headerName,
                                            Function<T, String> valueExtractor) {
        return CsvColumnConfig.<T>builder()
                .fieldName(fieldName)
                .headerName(headerName)
                .valueExtractor(valueExtractor)
                .build();
    }

    /**
     * Check if this column uses custom value extraction
     */
    public boolean hasCustomExtractor() {
        return valueExtractor != null;
    }
}