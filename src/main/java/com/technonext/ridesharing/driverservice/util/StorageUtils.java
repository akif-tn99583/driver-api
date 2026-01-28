package com.technonext.ridesharing.driverservice.util;

import lombok.NonNull;
import org.apache.commons.io.FilenameUtils;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Constants for storage paths to ensure consistency across the application
 */
public final class StorageUtils {

    private StorageUtils() {}

    public static final String BASE_PATH =  "drivers";


    public static String getStoragePath(@NonNull String originalFilename, @NonNull String filePath) {
        // Use Path for proper path construction
        Path path = Paths.get(BASE_PATH + filePath, generateRandomFileName(originalFilename));

        // Return normalized string representation
        return path.normalize().toString();
    }

    /**
     * Generate a random file name for an image
     */
    private static  String generateRandomFileName(@NonNull String originalFilename) {
        String extension = FilenameUtils.getExtension(originalFilename);
        String randomName = UUID.randomUUID().toString();

        if (!extension.isEmpty()) {
            randomName += "." + extension;
        }
        return randomName;
    }
}
