package com.technonext.ridesharing.driverservice.model.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Getter
public enum FileType {
    JPG("image/jpeg", "jpg", "jpeg"),
    PNG("image/png", "png"),
    HEIC("image/heic", "heic"),
    HEIF("image/heif", "heif"),
    CSV("text/csv", "csv"),
    PDF("application/pdf", "pdf");

    private final String mimeType;
    private final String[] extensions;

    FileType(String mimeType, String... extensions) {
        this.mimeType = mimeType;
        this.extensions = extensions;
    }

    public static boolean isValidFileType(String contentType, FileType... allowedTypes) {
        if (contentType == null || allowedTypes.length == 0) {
            return false;
        }

        return Arrays.stream(allowedTypes)
            .anyMatch(type -> type.getMimeType().equals(contentType));
    }

    public static FileType fromMimeType(String mimeType) {
        if (mimeType == null) {
            return null;
        }

        return Arrays.stream(FileType.values())
            .filter(type -> type.getMimeType().equals(mimeType))
            .findFirst()
            .orElse(null);
    }

    public static FileType fromExtension(String extension) {
        if (extension == null) {
            return null;
        }

        String cleanExtension = extension.toLowerCase().trim().replace(".", "");

        return Arrays.stream(FileType.values())
            .filter(type -> Arrays.asList(type.getExtensions()).contains(cleanExtension))
            .findFirst()
            .orElse(null);
    }

    public static List<String> getAllExtensions() {
        return Arrays.stream(FileType.values())
            .flatMap(type -> Arrays.stream(type.getExtensions()))
            .collect(Collectors.toList());
    }

    public static List<String> getAllMimeTypes() {
        return Arrays.stream(FileType.values())
            .map(FileType::getMimeType)
            .collect(Collectors.toList());
    }
}