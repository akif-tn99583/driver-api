package com.technonext.ridesharing.driverservice.security.otp;

import com.technonext.ridesharing.driverservice.constant.statusdictionary.AuthStatusDictionary;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.GlobalErrorStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.ConfigurationException;
import com.technonext.ridesharing.driverservice.exception.OtpGenerationException;
import com.technonext.ridesharing.driverservice.exception.OtpVerificationException;
import com.technonext.ridesharing.driverservice.config.properties.OtpProperties;
import com.technonext.ridesharing.driverservice.model.dto.internal.OtpVerificationDTO;
import com.technonext.ridesharing.driverservice.security.util.HashingUtils;
import com.technonext.ridesharing.driverservice.util.MaskingUtils;
import io.lettuce.core.RedisException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.technonext.ridesharing.driverservice.constant.AppConstants.*;

@Component
@Log4j2
@RequiredArgsConstructor
public class OtpUtils {
    private final OtpProperties otpProperties;
    private final StringRedisTemplate redisTemplate;
    private final MaskingUtils maskingUtils;
    private final HashingUtils hashingUtils;

    // ------------------------------------------------------------------------
    // OTP Generation Methods
    // ------------------------------------------------------------------------

    public String generateOtp(String secretKey, Long currentTimeSeconds, String hashAlgorithm)
            throws ConfigurationException {

        try {
            int otpDigit = otpProperties.getOtpDigit();
            int timeStepInterval = otpProperties.getTime().getStep();
            long timeStep = calculateTimeStep(currentTimeSeconds, timeStepInterval);
            Mac mac = initializeHmac(secretKey, hashAlgorithm);
            byte[] macBytes = computeHmac(mac, timeStep);

            return extractOtp(macBytes, otpDigit);
        } catch (NoSuchAlgorithmException e) {
            log.warn("OTP generation failed: Unsupported algorithm {}", hashAlgorithm);
            log.debug("Exception Details: ", e);
            throw new ConfigurationException(
                    AuthStatusDictionary.ALGORITHM_NOT_FOUND.getMessage(),
                    AuthStatusDictionary.ALGORITHM_NOT_FOUND.getStatusCode()
            );
        } catch (InvalidKeyException e) {
            log.warn("OTP generation failed: Invalid secret key", e);
            throw new ConfigurationException(
                    AuthStatusDictionary.INVALID_SECRET_KEY.getMessage(),
                    AuthStatusDictionary.INVALID_SECRET_KEY.getStatusCode()
            );
        }
    }

    /**
     * Combines identifier and device OTPs into a final OTP
     *
     * @param otpA     Mobile OTP
     * @param otpB     Device OTP
     * @param otpDigit Number of digits in the OTP
     * @return Combined OTP
     * @throws IllegalArgumentException if OTP length is invalid
     */
    public String combineOtp(String otpA, String otpB, int otpDigit) {
        if (otpA.length() < otpDigit || otpB.length() < otpDigit) {
            throw new IllegalArgumentException(
                    AuthStatusDictionary.INVALID_OTP_LENGTH.getMessage()
            );
        }
        return String.format("%c%c%c%c",
                otpA.charAt(1),
                otpB.charAt(0),
                otpB.charAt(1),
                otpA.charAt(0));
    }

    /**
     * Generates a hash of the OTP using SHA-256 with a salt derived from user identifiers.
     * This ensures that the same OTP for different users produces different hashes.
     *
     * @param otp                  the plaintext OTP to hash
     * @param driverIdentifierHash the hashed driver identifier (for salt generation)
     * @param deviceIdentifierHash the hashed device identifier (for salt generation)
     * @return the hashed OTP
     * @throws ConfigurationException if hashing fails
     */
    private String hashOtp(String otp, String driverIdentifierHash, String deviceIdentifierHash)
            throws ConfigurationException {
        try {
            // Create a unique salt for this user/device combination
            String salt = generateOtpSalt(driverIdentifierHash, deviceIdentifierHash);

            // Combine OTP with salt before hashing
            String saltedOtp = otp + salt;

            // Hash the salted OTP
            return hashingUtils.hashSecretBase(saltedOtp, OTP_HASH_ALGORITHM);

        } catch (Exception e) {
            log.warn("Failed to hash OTP: {}", e.getMessage());
            throw new ConfigurationException(
                    "OTP hashing failed",
                    "OTP_HASH_ERROR"
            );
        }
    }

    /**
     * Generates a consistent salt for OTP hashing based on user identifiers.
     * This ensures the same user gets the same salt across sessions.
     */
    private String generateOtpSalt(String driverIdentifierHash, String deviceIdentifierHash)
            throws ConfigurationException {
        String saltInput = OTP_HASH_SALT_PREFIX + driverIdentifierHash + deviceIdentifierHash;
        return hashingUtils.hashSecretBase(saltInput, OTP_HASH_ALGORITHM).substring(0, 16);
    }

// ------------------------------------------------------------------------
    // OTP Storage and Verification Methods
    // ------------------------------------------------------------------------

    /**
     * Stores the OTP, login session ID, and its generation timestamp in Redis using a hash structure.
     * A composite key is formed using the hashed driver and device identifiers.
     *
     * @param driverIdentifierHash Hashed identifier of the driver (e.g., identifier/email)
     * @param deviceIdentifierHash Hashed identifier of the device
     * @param otp                  One-time password to store
     * @param ttlInSeconds         Time-to-live (TTL) for the OTP in seconds
     * @throws OtpGenerationException if storing the OTP in Redis fails
     */
    public void storeOtp(
            String driverIdentifierHash,
            String deviceIdentifierHash,
            String otp,
            long ttlInSeconds
    ) throws OtpGenerationException {

        String otpKey = OTP_KEY_PATTERN.formatted(driverIdentifierHash, deviceIdentifierHash);
        Instant now = Instant.now();
        String maskedOtpKey = maskingUtils.maskRedisKey(otpKey);

        try {
            // Hash the OTP before storing
            String hashedOtp = hashOtp(otp, driverIdentifierHash, deviceIdentifierHash);

            Map<String, String> otpData = new HashMap<>();
            otpData.put(OTP, hashedOtp); // Store hashed OTP instead of plaintext
            otpData.put(OTP_GENERATED_AT, String.valueOf(now.getEpochSecond()));

            redisTemplate.opsForHash().putAll(otpKey, otpData);
            redisTemplate.expire(otpKey, ttlInSeconds, TimeUnit.SECONDS);

            log.info("Stored HASHED OTP and timestamp in Redis hash [key: {}]", maskedOtpKey);

        } catch (ConfigurationException e) {
            log.warn("Failed to hash OTP for storage [key: {}]: {}", otpKey, e.getMessage());
            throw new OtpGenerationException(
                    "OTP hashing failed during storage",
                    "OTP_HASH_STORAGE_ERROR"
            );
        } catch (RedisConnectionFailureException e) {
            log.warn("Redis connection failed while storing OTP [key: {}]: {}", otpKey, e.getMessage());
            throw new OtpGenerationException(
                    GlobalErrorStatusDictionary.REDIS_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.REDIS_ERROR.getStatusCode()
            );
        } catch (RedisException e) {
            log.warn("Redis error while storing OTP [key: {}]: {}", otpKey, e.getMessage());
            throw new OtpGenerationException(
                    GlobalErrorStatusDictionary.REDIS_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.REDIS_ERROR.getStatusCode()
            );
        }
    }


    /**
     * Validates whether a new OTP can be generated for the given driver and device identifiers.
     */
    public void validateOtpGenerationAllowed(
            String hashedIdentifierSecret,
            String hashedDeviceSecret,
            long minIntervalSeconds
    ) throws OtpGenerationException {
        String otpKey = OTP_KEY_PATTERN.formatted(hashedIdentifierSecret, hashedDeviceSecret);
        String maskedOtpKey = maskingUtils.maskRedisKey(otpKey);

        try {
            log.debug("Checking OTP generation cooldown for Redis key: {}", maskedOtpKey);

            String generatedAtStr = (String) redisTemplate.opsForHash().get(otpKey, OTP_GENERATED_AT);

            if (generatedAtStr != null) {
                long generatedAt = Long.parseLong(generatedAtStr);
                long secondsSinceLastOtp = Instant.now().getEpochSecond() - generatedAt;

                log.debug("Last OTP generated {} seconds ago for key: {}", secondsSinceLastOtp, maskedOtpKey);

                if (secondsSinceLastOtp < minIntervalSeconds) {
                    long waitTime = minIntervalSeconds - secondsSinceLastOtp;

                    log.warn("OTP request too frequent. Must wait {} more seconds for key: {}", waitTime, maskedOtpKey);

                    throw new OtpGenerationException(
                            AuthStatusDictionary.OTP_REQUEST_TOO_FREQUENT.getMessage(),
                            AuthStatusDictionary.OTP_REQUEST_TOO_FREQUENT.getStatusCode()
                    );
                }
            } else {
                log.debug("No previous OTP generation timestamp found for key: {}", maskedOtpKey);
            }
        } catch (RedisException e) {
            log.warn("Redis error for OTP [key: {}]: {}", maskedOtpKey, e.getMessage());
            throw new OtpGenerationException(
                    GlobalErrorStatusDictionary.REDIS_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.REDIS_ERROR.getStatusCode()
            );
        }
    }

    /**
     * Validates the OTP provided by the driver by comparing hashes.
     * The input OTP is hashed and compared against the stored hash.
     */
    public void validateOtp(OtpVerificationDTO params) throws OtpVerificationException {
        String otpKey = formatOtpKey(params);
        String maskedOtpKey = maskingUtils.maskRedisKey(otpKey);
        String cooldownKey = formatCooldownKey(params.getDriverIdentifierHash(), params.getDeviceIdentifierHash());

        checkCooldown(cooldownKey, maskedOtpKey);

        Map<Object, Object> otpData = fetchOtpData(otpKey, maskedOtpKey);
        validateOtpDataPresence(otpData, maskedOtpKey);

        String storedHashedOtp = (String) otpData.get(OTP);
        String generatedAtStr = (String) otpData.get(OTP_GENERATED_AT);

        validateOtpContentByHash(storedHashedOtp, generatedAtStr, params.getOtp(),
                params.getDriverIdentifierHash(), params.getDeviceIdentifierHash(),
                otpKey, maskedOtpKey, params);
        validateOtpExpiration(generatedAtStr, maskedOtpKey);

        log.info("OTP validated successfully for key: {}", maskedOtpKey);
    }

    /**
     * Validates the actual OTP value by comparing hashes instead of plaintext.
     */
    private void validateOtpContentByHash(String storedHashedOtp, String generatedAtStr, String inputOtp,
                                          String driverIdentifierHash, String deviceIdentifierHash,
                                          String otpKey, String maskedOtpKey, OtpVerificationDTO params)
            throws OtpVerificationException {

        if (storedHashedOtp == null || generatedAtStr == null) {
            log.warn("Null OTP hash or generation time for key: {}", maskedOtpKey);
            throw new OtpVerificationException(
                    AuthStatusDictionary.INVALID_OTP.getMessage(),
                    AuthStatusDictionary.INVALID_OTP.getStatusCode()
            );
        }

        try {
            // Hash the input OTP with the same salt
            String inputOtpHash = hashOtp(inputOtp, driverIdentifierHash, deviceIdentifierHash);

            // Compare hashes instead of plaintext
            if (!storedHashedOtp.equals(inputOtpHash)) {
                log.warn("Invalid OTP provided for key: {}", maskedOtpKey);
                handleIncorrectOtpAttempt(otpKey, params.getDriverIdentifierHash(), params.getDeviceIdentifierHash());
            }

        } catch (ConfigurationException e) {
            log.warn("Failed to hash input OTP for verification [key: {}]: {}", maskedOtpKey, e.getMessage());
            throw new OtpVerificationException(
                    AuthStatusDictionary.INVALID_OTP.getMessage(),
                    AuthStatusDictionary.INVALID_OTP.getStatusCode()
            );
        }
    }


    /**
     * Builds a Redis key for the OTP based on the driver and device identifiers.
     *
     * @param params the OTP verification request DTO
     * @return formatted Redis key string
     */
    public String formatOtpKey(OtpVerificationDTO params) {
        return OTP_KEY_PATTERN.formatted(params.getDriverIdentifierHash(), params.getDeviceIdentifierHash());
    }


    /**
     * Fetches OTP data stored in Redis.
     *
     * @param otpKey       Redis key for the OTP
     * @param maskedOtpKey masked key for logging
     * @return the data map retrieved from Redis
     * @throws OtpVerificationException if Redis fails or OTP data is missing
     */
    private Map<Object, Object> fetchOtpData(String otpKey, String maskedOtpKey) throws OtpVerificationException {
        try {
            Map<Object, Object> otpData = redisTemplate.opsForHash().entries(otpKey);
            if (otpData.isEmpty()) {
                log.warn("No OTP found in Redis for key: {}", maskedOtpKey);
                throw new OtpVerificationException(
                        AuthStatusDictionary.INVALID_OTP.getMessage(),
                        AuthStatusDictionary.INVALID_OTP.getStatusCode()
                );
            }
            return otpData;
        } catch (RedisConnectionFailureException | RedisException e) {
            log.warn("Redis error during OTP fetch for key {}: {}", maskedOtpKey, e.getMessage());
            throw new OtpVerificationException(
                    GlobalErrorStatusDictionary.REDIS_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.REDIS_ERROR.getStatusCode()
            );
        }
    }

    /**
     * Validates that required OTP fields are present in the data map.
     *
     * @param otpData      the map of OTP data from Redis
     * @param maskedOtpKey the masked Redis key for logging
     * @throws OtpVerificationException if required data is missing
     */
    private void validateOtpDataPresence(Map<Object, Object> otpData, String maskedOtpKey) throws OtpVerificationException {
        if (!otpData.containsKey(OTP) || !otpData.containsKey(OTP_GENERATED_AT)) {
            log.warn("Incomplete OTP data stored for key: {}", maskedOtpKey);
            throw new OtpVerificationException(
                    AuthStatusDictionary.INVALID_OTP.getMessage(),
                    AuthStatusDictionary.INVALID_OTP.getStatusCode()
            );
        }
    }

    /**
     * Validates the actual OTP value provided by the driver.
     * If OTP is incorrect, handles increment and threshold logic.
     *
     * @param storedOtp      OTP stored in Redis
     * @param generatedAtStr timestamp of OTP generation
     * @param inputOtp       OTP provided by driver
     * @param otpKey         Redis key for the OTP
     * @param maskedOtpKey   masked key for logging
     * @param params         request data
     * @throws OtpVerificationException if OTP is incorrect
     */
    private void validateOtpContent(String storedOtp, String generatedAtStr, String inputOtp,
                                    String otpKey, String maskedOtpKey, OtpVerificationDTO params) throws OtpVerificationException {
        if (storedOtp == null || generatedAtStr == null) {
            log.warn("Null OTP or generation time for key: {}", maskedOtpKey);
            throw new OtpVerificationException(
                    AuthStatusDictionary.INVALID_OTP.getMessage(),
                    AuthStatusDictionary.INVALID_OTP.getStatusCode()
            );
        }
        if (!storedOtp.equals(inputOtp)) {
            log.warn("Invalid OTP provided for key: {}", maskedOtpKey);
            handleIncorrectOtpAttempt(otpKey, params.getDriverIdentifierHash(), params.getDeviceIdentifierHash());
        }
    }

    /**
     * Checks if the OTP has expired.
     *
     * @param generatedAtStr OTP generation timestamp as string
     * @param maskedOtpKey   masked key for logging
     * @throws OtpVerificationException if the OTP is expired or timestamp is malformed
     */
    private void validateOtpExpiration(String generatedAtStr, String maskedOtpKey) throws OtpVerificationException {
        try {
            long generatedAtEpoch = Long.parseLong(generatedAtStr);
            long nowEpoch = Instant.now().getEpochSecond();
            long expirationSeconds = otpProperties.getTime().getOtpExpiration();

            if (nowEpoch > generatedAtEpoch + expirationSeconds) {
                log.warn("OTP expired for key: {}", maskedOtpKey);
                throw new OtpVerificationException(
                        AuthStatusDictionary.EXPIRED_OTP.getMessage(),
                        AuthStatusDictionary.EXPIRED_OTP.getStatusCode()
                );
            }
        } catch (NumberFormatException e) {
            log.warn("Invalid generatedAt timestamp format in Redis for key {}: {}", maskedOtpKey, e.getMessage());
            throw new OtpVerificationException(
                    AuthStatusDictionary.INVALID_OTP.getMessage(),
                    AuthStatusDictionary.INVALID_OTP.getStatusCode()
            );
        }
    }

    /**
     * Handles logic for incorrect OTP attempts including threshold and cooldown logic.
     *
     * @param otpKey     Redis key for OTP
     * @param driverHash driver identifier hash
     * @param deviceHash device identifier hash
     * @throws OtpVerificationException always throws an invalid OTP exception
     */
    private void handleIncorrectOtpAttempt(String otpKey, String driverHash, String deviceHash) throws OtpVerificationException {
        String maskedOtpKey = maskingUtils.maskRedisKey(otpKey);
        String incorrectOtpAttemptKey = formatIncorrectAttemptKey(driverHash, deviceHash);
        String cooldownKey = formatCooldownKey(driverHash, deviceHash);

        Long attempts = incrementAttemptCounter(incorrectOtpAttemptKey);
        handleAttemptThreshold(attempts, incorrectOtpAttemptKey, cooldownKey, maskedOtpKey);

        log.warn("Incorrect OTP attempt #{} for key: {}", attempts, maskedOtpKey);
        throwInvalidOtpException();
    }

    /**
     * Formats Redis key used to track incorrect OTP attempts.
     *
     * @param driverHash driver identifier hash
     * @param deviceHash device identifier hash
     * @return Redis key as String
     */
    private String formatIncorrectAttemptKey(String driverHash, String deviceHash) {
        return String.format(INCORRECT_OTP_ATTEMPT_KEY_PATTERN, driverHash, deviceHash);
    }

    /**
     * Formats Redis key used to track cooldown status after exceeding OTP attempts.
     *
     * @param driverHash driver identifier hash
     * @param deviceHash device identifier hash
     * @return Redis key as String
     */
    private String formatCooldownKey(String driverHash, String deviceHash) {
        return String.format(INCORRECT_OTP_ATTEMPT_COOLDOWN_KEY_PATTERN, driverHash, deviceHash);
    }

    /**
     * Checks whether the driver is currently in cooldown period.
     *
     * @param cooldownKey  Redis key for cooldown
     * @param maskedOtpKey masked key for logging
     * @throws OtpVerificationException if cooldown is active
     */
    private void checkCooldown(String cooldownKey, String maskedOtpKey) throws OtpVerificationException {
        if (redisTemplate.hasKey(cooldownKey)) {
            log.warn("Driver in OTP cooldown period for key: {}", maskedOtpKey);
            throw new OtpVerificationException(
                    AuthStatusDictionary.TOO_MANY_INCORRECT_ATTEMPTS.getMessage(),
                    AuthStatusDictionary.TOO_MANY_INCORRECT_ATTEMPTS.getStatusCode()
            );
        }
    }

    /**
     * Increments the counter tracking incorrect OTP attempts.
     * Sets the key TTL if it is a new key.
     *
     * @param incorrectOtpAttemptKey Redis key for tracking attempts
     * @return updated attempt count
     */
    private Long incrementAttemptCounter(String incorrectOtpAttemptKey) {
        Long attempts = redisTemplate.opsForValue().increment(incorrectOtpAttemptKey);
        if (attempts != null && attempts == 1L) {
            redisTemplate.expire(incorrectOtpAttemptKey, otpProperties.getTime().getAttemptWindowDuration());
        }
        return attempts;
    }

    /**
     * Enforces the max incorrect OTP attempt threshold.
     * Applies cooldown and resets counter if limit is hit.
     *
     * @param attempts               current attempt count
     * @param incorrectOtpAttemptKey Redis key for attempts
     * @param cooldownKey            Redis key for cooldown
     * @param maskedOtpKey           masked key for logging
     * @throws OtpVerificationException if threshold is exceeded
     */
    private void handleAttemptThreshold(Long attempts, String incorrectOtpAttemptKey, String cooldownKey, String maskedOtpKey) throws OtpVerificationException {
        int maxIncorrectOtpAttempt = otpProperties.getTime().getMaxIncorrectOtpAttempt();
        Duration cooldownDuration = otpProperties.getTime().getCooldownDuration();

        if (attempts != null && attempts >= maxIncorrectOtpAttempt) {
            redisTemplate.opsForValue().set(cooldownKey, "1", cooldownDuration);
            redisTemplate.delete(incorrectOtpAttemptKey);

            log.warn("Too many incorrect OTP attempts for key: {}, entering cooldown", maskedOtpKey);
            throw new OtpVerificationException(
                    AuthStatusDictionary.TOO_MANY_INCORRECT_ATTEMPTS.getMessage(),
                    AuthStatusDictionary.TOO_MANY_INCORRECT_ATTEMPTS.getStatusCode()
            );
        }
    }

    /**
     * Throws a generic invalid OTP exception.
     *
     * @throws OtpVerificationException always thrown with invalid OTP error
     */
    private void throwInvalidOtpException() throws OtpVerificationException {
        throw new OtpVerificationException(
                AuthStatusDictionary.INVALID_OTP.getMessage(),
                AuthStatusDictionary.INVALID_OTP.getStatusCode()
        );
    }


    // ------------------------------------------------------------------------
    // HMAC and Cryptographic Helper Methods
    // ------------------------------------------------------------------------

    /**
     * Calculates the time step based on the current time and interval.
     *
     * @param currentTimeSeconds The current time in seconds.
     * @param timeStepInterval   The time interval for OTP validity (in seconds).
     * @return The calculated time step.
     */
    private long calculateTimeStep(long currentTimeSeconds, int timeStepInterval) {
        return currentTimeSeconds / timeStepInterval;
    }

    /**
     * Creates an HMAC instance initialized with the secret key and specified algorithm.
     *
     * @param secretKey The secret key for HMAC.
     * @param algorithm The HMAC algorithm (e.g., HmacSHA512, HmacSHA256).
     * @return A Mac instance initialized with the given secret key and algorithm.
     * @throws NoSuchAlgorithmException If the specified algorithm is not available.
     * @throws InvalidKeyException      If the key is invalid for the algorithm.
     */
    private Mac initializeHmac(String secretKey, String algorithm) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance(algorithm);
        SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), algorithm);
        mac.init(secretKeySpec);
        return mac;
    }

    /**
     * Generates the OTP HMAC using the time step.
     *
     * @param mac      The Mac instance initialized with the secret key and algorithm.
     * @param timeStep The time step used to generate the HMAC.
     * @return A byte array representing the HMAC.
     */
    private byte[] computeHmac(Mac mac, long timeStep) {
        return mac.doFinal(longToBytes(timeStep));
    }

    /**
     * Extracts an OTP from the given HMAC-generated byte array.
     *
     * @param macBytes The HMAC-generated byte array.
     * @param digit    The number of digits in the OTP.
     * @return A string representing the OTP.
     */
    private String extractOtp(byte[] macBytes, int digit) {
        int dynamicOffset = macBytes[macBytes.length - 1] & 0xF;
        int binary = ((macBytes[dynamicOffset] & 0x7F) << 24)
                | ((macBytes[dynamicOffset + 1] & 0xFF) << 16)
                | ((macBytes[dynamicOffset + 2] & 0xFF) << 8)
                | (macBytes[dynamicOffset + 3] & 0xFF);
        int otp = binary % MODULUS[digit]; // Precomputed mod values for 4, 6 digits

        // Create a proper format string without concatenation
        String formatPattern = "%0" + digit + "d";
        return String.format(formatPattern, otp);
    }

    /**
     * Converts a long value to a byte array (8 bytes long).
     *
     * @param value The long value to be converted.
     * @return A byte array representing the long value.
     */
    private byte[] longToBytes(long value) {
        return ByteBuffer.allocate(Long.BYTES).putLong(value).array();
    }

    // ------------------------------------------------------------------------
    // Redis Helper Methods
    // ------------------------------------------------------------------------

    /**
     * Retrieves the last OTP generation time from Redis.
     *
     * @param key       The Redis key to retrieve
     * @param maskedKey The masked key for logging
     * @return The OTP generation time as a string, or null if not found
     * @throws OtpVerificationException if there's an error accessing Redis
     */
    private String getLastOtpTimeFromRedis(String key, String maskedKey) throws OtpVerificationException {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (RedisException e) {
            log.warn("Redis error while checking OTP expiry for key: '{}'", maskedKey, e);
            throw new OtpVerificationException(
                    GlobalErrorStatusDictionary.REDIS_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.REDIS_ERROR.getStatusCode()
            );
        }
    }

    /**
     * Validates the identifier secret input.
     *
     * @param mobileSecret The identifier secret to validate
     * @throws OtpVerificationException if the identifier secret is null or empty
     */
    private void validateInput(String mobileSecret) throws OtpVerificationException {
        if (mobileSecret == null || mobileSecret.isEmpty()) {
            log.warn("OTP expiry check failed: Empty identifier secret.");
            throw new OtpVerificationException(
                    AuthStatusDictionary.INVALID_HASHED_SECRET.getMessage(),
                    AuthStatusDictionary.INVALID_HASHED_SECRET.getStatusCode()
            );
        }
    }


    /**
     * Deletes the OTP Redis key associated with the given OTP verification parameters.
     * <p>
     * This should be called after successful OTP verification and driver authentication
     * to ensure the OTP is invalidated and cannot be reused.
     * </p>
     *
     * @param params the OTP verification parameters containing driver and device identifiers
     */
    public void deleteOtpKey(OtpVerificationDTO params) {
        String otpKey = formatOtpKey(params);
        String maskedOtpKey = maskingUtils.maskRedisKey(otpKey);

        redisTemplate.delete(otpKey);
        log.info("Deleted OTP Redis key: {}", maskedOtpKey);
    }


}