package com.technonext.ridesharing.driverservice.util.csv;

import com.opencsv.CSVWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Generic CSV generator that works with any entity/DTO type.
 * Uses OpenCSV for RFC 4180 compliant CSV generation.
 * <p>
 * Features:
 * - Reflection-based field extraction
 * - Custom value extractors support
 * - Streaming output (memory efficient)
 * - Proper CSV escaping (commas, quotes, newlines)
 * - Configurable date/time formatting
 * - Null value handling
 */
@Slf4j
@Service
public class GenericCsvGenerator {

    private static final String DEFAULT_NULL_VALUE = "";
    private static final DateTimeFormatter DEFAULT_DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DEFAULT_DATETIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    /**
     * Generate CSV and write to OutputStream.
     *
     * @param data List of entities/DTOs to export
     * @param columns Column configurations defining what to export
     * @param outputStream Target output stream (HTTP response, file, etc.)
     * @param includeHeader Whether to include a header row
     * @param <T> Entity/DTO type
     * @throws CsvGenerationException if generation fails
     */
    public <T> void generateCsv(List<T> data,
                                List<CsvColumnConfig<T>> columns,
                                OutputStream outputStream,
                                boolean includeHeader) {

        validateInputs(data, columns);

        try (CSVWriter csvWriter = new CSVWriter(
                new OutputStreamWriter(outputStream, StandardCharsets.UTF_8),
                CSVWriter.DEFAULT_SEPARATOR,
                CSVWriter.DEFAULT_QUOTE_CHARACTER,
                CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                CSVWriter.DEFAULT_LINE_END)) {

            // Write a header row if requested
            if (includeHeader) {
                writeHeader(csvWriter, columns);
            }

            // Write data rows
            writeDataRows(csvWriter, data, columns);

            log.info("CSV generation completed. Rows: {}, Columns: {}",
                    data.size(), columns.size());

        } catch (Exception e) {
            log.error("CSV generation failed", e);
            throw new CsvGenerationException("Failed to generate CSV: " + e.getMessage(), e);
        }
    }

    /**
     * Overload with default includeHeader=true
     */
    public <T> void generateCsv(List<T> data,
                                List<CsvColumnConfig<T>> columns,
                                OutputStream outputStream) {
        generateCsv(data, columns, outputStream, true);
    }

    /**
     * Write header row
     */
    private <T> void writeHeader(CSVWriter writer, List<CsvColumnConfig<T>> columns) {
        String[] headers = columns.stream()
                .map(CsvColumnConfig::getHeaderName)
                .toArray(String[]::new);
        writer.writeNext(headers);
    }

    /**
     * Write all data rows
     */
    private <T> void writeDataRows(CSVWriter writer,
                                   List<T> data,
                                   List<CsvColumnConfig<T>> columns) {

        for (T entity : data) {
            String[] row = extractRowData(entity, columns);
            writer.writeNext(row);
        }
    }

    /**
     * Extract data for a single row
     */
    private <T> String[] extractRowData(T entity, List<CsvColumnConfig<T>> columns) {
        return columns.stream()
                .map(column -> extractCellValue(entity, column))
                .toArray(String[]::new);
    }

    /**
     * Extract value for a single cell
     */
    private <T> String extractCellValue(T entity, CsvColumnConfig<T> column) {
        try {
            // Use a custom extractor if provided
            if (column.hasCustomExtractor()) {
                String value = column.getValueExtractor().apply(entity);
                return formatValue(value);
            }

            // Otherwise use reflection
            return extractValueByReflection(entity, column.getFieldName());

        } catch (Exception e) {
            log.error("Failed to extract value for column: {}", column.getFieldName(), e);
            throw new CsvGenerationException(
                    "Failed to extract value for column '" + column.getFieldName() + "': " + e.getMessage(), e);
        }
    }

    /**
     * Extract field value using reflection
     */
    private <T> String extractValueByReflection(T entity, String fieldName) throws Exception {
        Field field = findField(entity.getClass(), fieldName);
        field.setAccessible(true);
        Object value = field.get(entity);
        return formatValue(value);
    }

    /**
     * Find field in class hierarchy (supports inheritance)
     */
    private Field findField(Class<?> clazz, String fieldName) {
        Class<?> currentClass = clazz;

        while (currentClass != null) {
            try {
                return currentClass.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                currentClass = currentClass.getSuperclass();
            }
        }

        throw new CsvGenerationException(
                "Field '" + fieldName + "' not found in class " + clazz.getName());
    }

    /**
     * Format value to string with proper type handling
     */
    private String formatValue(Object value) {
        if (value == null) {
            return DEFAULT_NULL_VALUE;
        }

        // Handle date/time types
        if (value instanceof LocalDateTime) {
            return ((LocalDateTime) value).format(DEFAULT_DATETIME_FORMATTER);
        }
        if (value instanceof LocalDate) {
            return ((LocalDate) value).format(DEFAULT_DATE_FORMATTER);
        }

        // Handle enums
        if (value instanceof Enum) {
            return ((Enum<?>) value).name();
        }

        // Default: toString()
        return value.toString();
    }

    /**
     * Validate inputs before processing
     */
    private <T> void validateInputs(List<T> data, List<CsvColumnConfig<T>> columns) {
        if (columns == null || columns.isEmpty()) {
            throw new CsvGenerationException("Column configurations cannot be null or empty");
        }

        if (data == null) {
            throw new CsvGenerationException("Data list cannot be null");
        }

        // Validate no duplicate field names
        long uniqueFields = columns.stream()
                .map(CsvColumnConfig::getFieldName)
                .distinct()
                .count();

        if (uniqueFields != columns.size()) {
            throw new CsvGenerationException("Duplicate field names found in column configurations");
        }
    }
}