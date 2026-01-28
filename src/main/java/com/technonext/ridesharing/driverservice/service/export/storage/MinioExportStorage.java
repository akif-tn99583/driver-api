package com.technonext.ridesharing.driverservice.service.export.storage;

import com.technonext.filemanager.service.FileManagerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Service for uploading export files to storage (MinIO/S3) and generating pre-signed URLs.
 * <p>
 * Uses existing FileManagerService abstraction from com.technonext:fileManager.
 * This service handles file upload and URL generation for export jobs.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MinioExportStorage {

    private final FileManagerService fileManagerService;

    private static final String EXPORT_FOLDER = "exports/";
    private static final long PRESIGNED_URL_EXPIRY_SECONDS = 3600L; // 1 hour

    /**
     * Upload CSV file to storage and return pre-signed URL.
     *
     * @param jobId Job identifier (used in object path)
     * @param fileName Original filename
     * @param csvBytes CSV file content
     * @return Pre-signed URL valid for 1 hour
     * @throws RuntimeException if upload fails
     */
    public String uploadCsvAndGetUrl(String jobId, String fileName, byte[] csvBytes) {
        String objectPath = buildObjectPath(jobId, fileName);

        try {
            log.info("Uploading CSV to storage: jobId={}, path={}, size={} bytes",
                    jobId, objectPath, csvBytes.length);

            // Convert byte array to MultipartFile-like object
            MultipartFile multipartFile = new ByteArrayMultipartFile(
                    csvBytes,
                    fileName,
                    "text/csv"
            );

            // Upload file using FileManagerService
            fileManagerService.upload(multipartFile, objectPath, true);

            log.info("CSV uploaded successfully: jobId={}, path={}", jobId, objectPath);

            // Generate pre-signed URL (valid for 1 hour)
            String presignedUrl = fileManagerService.downloadLinkGenerate(
                    objectPath,
                    PRESIGNED_URL_EXPIRY_SECONDS
            );

            log.info("Pre-signed URL generated: jobId={}, expiresIn={}s",
                    jobId, PRESIGNED_URL_EXPIRY_SECONDS);

            return presignedUrl;

        } catch (IOException e) {
            log.error("Failed to upload CSV to storage: jobId={}, path={}",
                    jobId, objectPath, e);
            throw new RuntimeException("Storage upload failed: " + e.getMessage(), e);
        }
    }

    /**
     * Calculate when the pre-signed URL will expire.
     *
     * @return LocalDateTime of expiry
     */
    public LocalDateTime getUrlExpiryTime() {
        return LocalDateTime.now().plusSeconds(PRESIGNED_URL_EXPIRY_SECONDS);
    }

    /**
     * Build storage object path.
     * Format: exports/{jobId}/{fileName}
     * <p>
     * Example: exports/550e8400-e29b-41d4-a716-446655440000/drivers_export_20241217.csv
     */
    private String buildObjectPath(String jobId, String fileName) {
        return EXPORT_FOLDER + jobId + "/" + fileName;
    }

    /**
     * Simple MultipartFile implementation for byte arrays.
     * Used to adapt byte[] CSV data to FileManagerService's MultipartFile parameter.
     */
    private static class ByteArrayMultipartFile implements MultipartFile {
        private final byte[] content;
        private final String name;
        private final String contentType;

        public ByteArrayMultipartFile(byte[] content, String name, String contentType) {
            this.content = content;
            this.name = name;
            this.contentType = contentType;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getOriginalFilename() {
            return name;
        }

        @Override
        public String getContentType() {
            return contentType;
        }

        @Override
        public boolean isEmpty() {
            return content == null || content.length == 0;
        }

        @Override
        public long getSize() {
            return content.length;
        }

        @Override
        public byte[] getBytes() {
            return content;
        }

        @Override
        public java.io.InputStream getInputStream() {
            return new ByteArrayInputStream(content);
        }

        @Override
        public void transferTo(java.io.File dest) throws IOException, IllegalStateException {
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(dest)) {
                fos.write(content);
            }
        }
    }
}