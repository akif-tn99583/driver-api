package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.exception.ConfigurationException;
import com.technonext.ridesharing.driverservice.exception.TokenException;
import com.technonext.ridesharing.driverservice.model.dto.response.RefreshTokenResponse;

/**
 * Service responsible for managing refresh tokens:
 * validation, rotation, revocation, and storage for drivers.
 * Also provides token hashing utilities.
 */
public interface RefreshTokenService {

    /**
     * Validate the provided refresh token for a driver, rotate it (issue a new refresh token),
     * and issue a new access token.
     *
     * @param refreshToken the refresh token provided by the client
     * @return {@link RefreshTokenResponse} containing new access and refresh tokens
     * @throws TokenException       if the token is invalid, expired, reused, or version mismatch
     */
    RefreshTokenResponse refreshAccessToken(String refreshToken)
            throws TokenException;

    /**
     * Revoke the driver's refresh token and remove associated session data.
     *
     * @param driverId  the driver whose refresh token should be revoked
     * @param sessionId the session ID associated with the refresh token
     */
    void revokeRefreshToken(String driverId, String sessionId);

    /**
     * Generate a secure hash for the given token.
     *
     * @param token the token to hash
     * @return hashed representation of the token
     * @throws ConfigurationException if hashing configuration is invalid
     */
    String hashToken(String token) throws ConfigurationException;

    /**
     * Store the hashed refresh token in Redis for the given driver.
     * Typically called immediately after token creation.
     *
     * @param driverId     the driver's ID
     * @param refreshToken the refresh token to hash and store
     * @throws ConfigurationException if hashing or storage fails
     */
    void storeRefreshTokenHash(String driverId, String refreshToken) throws ConfigurationException;
}
