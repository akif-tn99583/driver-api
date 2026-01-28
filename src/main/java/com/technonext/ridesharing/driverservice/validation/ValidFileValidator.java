package com.technonext.ridesharing.driverservice.validation;

import com.technonext.ridesharing.driverservice.constant.MessageConstants;
import com.technonext.ridesharing.driverservice.model.enums.FileType;
import com.technonext.ridesharing.driverservice.annotation.ValidFile;
import com.technonext.ridesharing.driverservice.service.MaliciousFileDetectionService;
import com.technonext.ridesharing.driverservice.service.MaliciousFileDetectionService.MaliciousFileCheckResult;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.stream.Collectors;

@Log4j2
public class ValidFileValidator implements ConstraintValidator<ValidFile, MultipartFile> {

    private FileType[] allowedTypes;
    private long maxSizeBytes;
    private boolean required;
    private boolean checkMalicious;

    @Autowired
    private MaliciousFileDetectionService maliciousFileDetectionService;

    @Override
    public void initialize(ValidFile constraintAnnotation) {
        this.allowedTypes = constraintAnnotation.allowedTypes();
        this.maxSizeBytes = constraintAnnotation.maxSizeBytes();
        this.required = constraintAnnotation.required();
        this.checkMalicious = constraintAnnotation.checkMalicious();
    }

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {
        // Clear default constraint violation message
        context.disableDefaultConstraintViolation();

        // Check if file is required
        if (file == null || file.isEmpty()) {
            if (required) {
                context.buildConstraintViolationWithTemplate(MessageConstants.File.FILE_NOT_PROVIDED)
                    .addConstraintViolation();
                return false;
            }
            return true; // If not required, null file is valid
        }

        // Check file size
        if (file.getSize() > maxSizeBytes) {
            String formattedSize = formatFileSize(maxSizeBytes);
            context.buildConstraintViolationWithTemplate(
                            MessageConstants.File.FILE_SIZE_EXCEEDED + formattedSize)
                .addConstraintViolation();
            return false;
        }

        // Check file type
        String contentType = file.getContentType();
        String originalFilename = file.getOriginalFilename();

        // Try to determine file type from extension if content type is null or not recognized
        if (contentType == null || !FileType.isValidFileType(contentType, allowedTypes)) {
            if (originalFilename != null) {
                String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
                FileType fileTypeFromExtension = FileType.fromExtension(extension);

                if (fileTypeFromExtension == null || !Arrays.asList(allowedTypes).contains(fileTypeFromExtension)) {
                    String allowedTypesStr = Arrays.stream(allowedTypes)
                        .map(FileType::name)
                        .collect(Collectors.joining(", "));

                    context.buildConstraintViolationWithTemplate(
                                    MessageConstants.File.FILE_TYPE_NOT_ALLOWED + allowedTypesStr)
                        .addConstraintViolation();
                    return false;
                }
            } else {
                // Cannot determine file type
                String allowedTypesStr = Arrays.stream(allowedTypes)
                    .map(FileType::name)
                    .collect(Collectors.joining(", "));

                context.buildConstraintViolationWithTemplate(
                                MessageConstants.File.FILE_TYPE_NOT_ALLOWED + allowedTypesStr)
                    .addConstraintViolation();
                return false;
            }
        }

        // Check for malicious content if enabled
        if (checkMalicious) {
            try {
                MaliciousFileCheckResult result = maliciousFileDetectionService.scanFile(file);
                if (result.malicious()) {
                    context.buildConstraintViolationWithTemplate(
                            result.reason())
                        .addConstraintViolation();
                    return false;
                }
            } catch (IOException e) {
                log.error("Error scanning file for malicious content", e);
                context.buildConstraintViolationWithTemplate(
                        "Could not scan file for malicious content: " + e.getMessage())
                    .addConstraintViolation();
                return false;
            }
        }

        return true;
    }

    private String formatFileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " bytes";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.2f KB", bytes / 1024.0);
        } else {
            return String.format("%.2f MB", bytes / (1024.0 * 1024));
        }
    }
}