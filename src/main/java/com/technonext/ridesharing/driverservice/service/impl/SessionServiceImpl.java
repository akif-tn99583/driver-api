package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.model.dto.internal.SessionMetadata;
import com.technonext.ridesharing.driverservice.model.entity.LoginSession;
import com.technonext.ridesharing.driverservice.repository.LoginSessionRepository;
import com.technonext.ridesharing.driverservice.security.config.TokenProperties;
import com.technonext.ridesharing.driverservice.service.SessionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.technonext.ridesharing.driverservice.constant.AppConstants.DRIVER_KEY_PREFIX;
import static com.technonext.ridesharing.driverservice.constant.AppConstants.PREFIX_BLACKLIST;

@Service
@RequiredArgsConstructor
@Log4j2
public class SessionServiceImpl implements SessionService {

    private final StringRedisTemplate redisTemplate;
    private final LoginSessionRepository loginSessionRepository;
    private final TokenProperties tokenProperties;

    private static final String REASON_LOGIN_FROM_ANOTHER_DEVICE = "LOGIN_FROM_ANOTHER_DEVICE";
    private static final String ID = ":id:";
    private static final String SESSION_KEY_SUFFIX = "session";
    private static final int INITIAL_TOKEN_VERSION = 1;

    @Override
    @Transactional
    public SessionMetadata createNewSession(String subjectId, String deviceId, String ipAddress, String userAgent) {
        Instant now = Instant.now();

        // Invalidate any existing session in Redis + DB
        invalidateExistingSession(subjectId, REASON_LOGIN_FROM_ANOTHER_DEVICE);

        // Create and return new session
        return createSession(subjectId, deviceId, now, ipAddress, userAgent);
    }

    @Override
    @Transactional
    public void invalidateExistingSession(String subjectId, String reason) {
        String sessionHashKey = getSessionKey(subjectId);

        // Revoke session in DB
        revokeDbSession(subjectId, Instant.now(), reason);

        Map<Object, Object> sessionData = redisTemplate.opsForHash().entries(sessionHashKey);
        if (sessionData.isEmpty()) {
            log.debug("No active session to invalidate (subjectId={})", subjectId);
            return;
        }

        String sessionId = (String) sessionData.get("sessionId");

        // Remove Redis keys
        redisTemplate.delete(sessionHashKey);
        redisTemplate.delete(getSessionValueKey(sessionId));

        log.info("Invalidated session (subjectId={}, sessionId={})", subjectId, sessionId);
    }

    @Override
    public void blacklistAccessToken(String jwtId, Date expiry) {
        if (jwtId == null || expiry == null) {
            log.warn("Cannot blacklist token — jwtId or expiry is null");
            return;
        }

        long ttlMillis = expiry.getTime() - System.currentTimeMillis();
        if (ttlMillis <= 0) return;

        redisTemplate.opsForValue().set(DRIVER_KEY_PREFIX + PREFIX_BLACKLIST + jwtId, "true", Duration.ofMillis(ttlMillis));
        log.info("Access token blacklisted (jti={})", jwtId);
    }

    // ---------------------- PRIVATE HELPERS ----------------------

    private void revokeDbSession(String subjectId, Instant now, String reason) {
        int revoked = loginSessionRepository.revokeActiveSession(subjectId, now, reason);
        if (revoked > 0) {
            log.info("Revoked {} DB session(s) for subjectId={}", revoked, subjectId);
        }
    }

    private String getSessionKey(String subjectId) {
        return DRIVER_KEY_PREFIX + ":" + subjectId + ":" + SESSION_KEY_SUFFIX;
    }

    private String getSessionValueKey(String sessionId) {
        return SESSION_KEY_SUFFIX + ID + sessionId;
    }

    private SessionMetadata createSession(String subjectId, String deviceId, Instant now, String ipAddress, String userAgent) {
        String sessionId = UUID.randomUUID().toString();
        int tokenVersion = INITIAL_TOKEN_VERSION;

        // Redis hash
        Map<String, String> sessionHash = new HashMap<>();
        sessionHash.put("sessionId", sessionId);
        sessionHash.put("deviceId", deviceId);
        sessionHash.put("tokenVersion", String.valueOf(tokenVersion));

        String sessionHashKey = getSessionKey(subjectId);

        // Store in Redis
        redisTemplate.opsForHash().putAll(sessionHashKey, sessionHash);
        redisTemplate.expire(sessionHashKey, Duration.ofMillis(tokenProperties.getSessionExpiration()));
        redisTemplate.opsForValue().set(getSessionValueKey(sessionId), subjectId,
                Duration.ofMillis(tokenProperties.getSessionExpiration()));

        log.info("Created new session (subjectId={}, deviceId={}, sessionId={})", subjectId, deviceId, sessionId);

        // Persist in DB
        LoginSession loginSession = LoginSession.builder()
                .sessionId(UUID.fromString(sessionId))
                .driverId(subjectId)
                .deviceId(deviceId)
                .tokenVersion(tokenVersion)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .lastAccessAt(now)
                .build();

        loginSessionRepository.save(loginSession);

        return SessionMetadata.builder()
                .sessionId(sessionId)
                .deviceId(deviceId)
                .tokenVersion(tokenVersion)
                .build();
    }
}
