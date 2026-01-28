package com.technonext.ridesharing.driverservice.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface MaliciousFileDetectionService {
    /**
     * Check if a file is potentially malicious
     *
     * @param file The file to check
     * @return Result of the malicious file check
     * @throws IOException if there's an error reading the file
     */
    MaliciousFileCheckResult scanFile(MultipartFile file) throws IOException;

    /**
     * Result of a malicious file check
     */
    record MaliciousFileCheckResult(boolean malicious, String reason) {
        /**
         * Create a result for a safe file
         */
        public static MaliciousFileCheckResult safe() {
            return new MaliciousFileCheckResult(false, null);
        }

        /**
         * Create a result for a malicious file
         */
        public static MaliciousFileCheckResult malicious(String reason) {
            return new MaliciousFileCheckResult(true, reason);
        }
    }
}