package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.exception.SessionConflictException;
import com.technonext.ridesharing.driverservice.model.dto.internal.SessionMetadata;

import java.util.Date;

public interface SessionService {

    /**
     * Creates a new session for the given subject and device.
     * Enforces single-device login by automatically invalidating
     * any existing active session for the subject.
     *
     * @param subjectId the unique ID of the subject (driver, user, admin, etc.)
     * @param deviceId  the unique device identifier
     * @return SessionMetadata containing sessionId, tokenVersion, and issued timestamp
     * @throws SessionConflictException if an existing session cannot be invalidated
     */
    SessionMetadata createNewSession(String subjectId, String deviceId, String ipAddress, String userAgent) throws SessionConflictException;

    /**
     * Invalidates the current active session for the subject, if any exists.
     * This is used when enforcing single-session policies or when
     * a subject logs out manually.
     *
     * @param subjectId the unique ID of the subject
     * @param reason    reason for invalidating the session
     * @throws SessionConflictException if the session cannot be invalidated
     */
    void invalidateExistingSession(String subjectId, String reason) throws SessionConflictException;

    /**
     * Blacklists an access token using its JWT ID.
     * This ensures that even if the token is leaked, it cannot be reused.
     *
     * @param jwtId       JWT ID of the token
     * @param tokenExpiry expiration time of the token
     */
    void blacklistAccessToken(String jwtId, Date tokenExpiry);
}
