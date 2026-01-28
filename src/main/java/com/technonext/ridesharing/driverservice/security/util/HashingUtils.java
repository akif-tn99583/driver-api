package com.technonext.ridesharing.driverservice.security.util;

import com.technonext.ridesharing.driverservice.constant.statusdictionary.AuthStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.ConfigurationException;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.codec.binary.Base32;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Component
@Log4j2
@RequiredArgsConstructor
public class HashingUtils {
    private final Base32 base32 = new Base32();

    /**
     * Hashes the provided secret base string and returns the Base32-encoded result.
     *
     * @param secretBase The secret base to be hashed.
     * @param hashAlgorithm The hashing algorithm to be used.
     * @return A Base32-encoded hashed result.
     * @throws ConfigurationException if the specified algorithm is not found.
     */
    public String hashSecretBase(String secretBase, String hashAlgorithm) throws ConfigurationException {
        try {
            // Create a MessageDigest instance with the specified hashing algorithm
            MessageDigest digest = MessageDigest.getInstance(hashAlgorithm);
            byte[] hashBytes = digest.digest(secretBase.getBytes(StandardCharsets.UTF_8)); // Explicit UTF-8 encoding
            return base32.encodeToString(hashBytes).replace("=", ""); // Remove padding
        } catch (NoSuchAlgorithmException e) {
            log.warn("OTP generation failed: Unsupported algorithm {}", hashAlgorithm, e);
            throw new ConfigurationException(
                    AuthStatusDictionary.ALGORITHM_NOT_FOUND.getMessage(),
                    AuthStatusDictionary.ALGORITHM_NOT_FOUND.getStatusCode()
            );
        }
    }
}
