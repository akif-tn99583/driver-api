package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.model.enums.FileType;
import com.technonext.ridesharing.driverservice.service.MaliciousFileDetectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Log4j2
public class MaliciousFileDetectionServiceImpl implements MaliciousFileDetectionService {

    // Known file signatures (magic numbers) in hex
    private static final Map<FileType, byte[][]> FILE_SIGNATURES = new HashMap<>();

    // Initialize file signatures for different file types
    static {
        // JPEG signatures
        FILE_SIGNATURES.put(FileType.JPG, new byte[][]{
            {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0},
            {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE1},
            {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE8}
        });

        // PNG signature
        FILE_SIGNATURES.put(FileType.PNG, new byte[][]{
            {(byte) 0x89, (byte) 0x50, (byte) 0x4E, (byte) 0x47, (byte) 0x0D, (byte) 0x0A, (byte) 0x1A, (byte) 0x0A}
        });

        // HEIC/HEIF signatures (uses ISO Base Media File Format)
        FILE_SIGNATURES.put(FileType.HEIC, new byte[][]{
            {(byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x18, (byte) 0x66, (byte) 0x74, (byte) 0x79, (byte) 0x70}
        });

        FILE_SIGNATURES.put(FileType.HEIF, new byte[][]{
            {(byte) 0x00, (byte) 0x00, (byte) 0x00, (byte) 0x18, (byte) 0x66, (byte) 0x74, (byte) 0x79, (byte) 0x70}
        });

        // PDF signature
        FILE_SIGNATURES.put(FileType.PDF, new byte[][]{
            {(byte) 0x25, (byte) 0x50, (byte) 0x44, (byte) 0x46}
        });
    }

    private final Tika tika = new Tika();

    @Override
    public MaliciousFileCheckResult scanFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return MaliciousFileCheckResult.safe();
        }

        byte[] fileBytes = file.getBytes();
        String declaredContentType = file.getContentType();

        // Check 1: File size
        if (fileBytes.length == 0) {
            return MaliciousFileCheckResult.malicious("EMPTY_FILE");
        }

        // Check 2: Content type verification using Apache Tika
        String detectedContentType = tika.detect(fileBytes);
        if (!detectedContentType.equals(declaredContentType)) {
            return MaliciousFileCheckResult.malicious(
                "Content type mismatch. Declared: " + declaredContentType +
                    ", Detected: " + detectedContentType);
        }

        // Check 3: File signature verification
        FileType fileType = FileType.fromMimeType(declaredContentType);
        if (fileType != null && !verifyFileSignature(fileBytes, fileType)) {
            return MaliciousFileCheckResult.malicious("Invalid file signature for declared file type");
        }

        // Check 4: For image files, verify that they can be loaded as images
        if (isImageType(fileType) && !isValidImage(fileBytes)) {
                return MaliciousFileCheckResult.malicious("File cannot be processed as a valid image");
            }


        // All checks passed
        return MaliciousFileCheckResult.safe();
    }

    private boolean verifyFileSignature(byte[] fileBytes, FileType fileType) {
        if (!FILE_SIGNATURES.containsKey(fileType)) {
            return true; // No signature to check
        }

        byte[][] signatures = FILE_SIGNATURES.get(fileType);
        for (byte[] signature : signatures) {
            if (startsWithSignature(fileBytes, signature)) {
                return true;
            }
        }

        return false;
    }

    private boolean startsWithSignature(byte[] fileBytes, byte[] signature) {
        if (fileBytes.length < signature.length) {
            return false;
        }

        for (int i = 0; i < signature.length; i++) {
            if (fileBytes[i] != signature[i]) {
                return false;
            }
        }

        return true;
    }

    private boolean isImageType(FileType fileType) {
        return fileType == FileType.JPG || fileType == FileType.PNG ||
            fileType == FileType.HEIC || fileType == FileType.HEIF;
    }

    private boolean isValidImage(byte[] fileBytes) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(fileBytes));
            return image != null;
        } catch (IOException e) {
            log.warn("Error validating image: {}", e.getMessage());
            return false;
        }
    }
}