package com.technonext.ridesharing.driverservice.security.util;

import com.technonext.ridesharing.driverservice.model.enums.SessionStatus;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.technonext.ridesharing.driverservice.constant.AppConstants.PREFIX_BLACKLIST;

@Log4j2
@Component
public class TokenValidationUtil {

    private final StringRedisTemplate redisTemplate;

    public TokenValidationUtil(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // ------------------------------------------------------------
    // TOKEN BLACKLIST
    // ------------------------------------------------------------
    public boolean isTokenBlacklisted(String jwtId, String keyPrefix) {

        String key = keyPrefix + PREFIX_BLACKLIST + jwtId;
        boolean blacklisted = redisTemplate.hasKey(key);

        log.debug("TokenValidationUtil: isTokenBlacklisted(jti={}) → {}", jwtId, blacklisted);
        return blacklisted;
    }

    // ------------------------------------------------------------
    // SESSION VALIDATION (returns true = INVALID)
    // ------------------------------------------------------------
    public SessionStatus getSessionStatus(String subjectId, String sessionId, String deviceId, int tokenVersion, String keyPrefix) {

        if (!areRequiredFieldsPresent(subjectId, sessionId, deviceId) || redisTemplate == null) {
            return SessionStatus.INVALID;
        }

        String sessionHashKey  = getSessionHashKey(subjectId, keyPrefix);
        String sessionValueKey = getSessionValueKey(sessionId);

        Map<Object, Object> sessionData = redisTemplate.opsForHash().entries(sessionHashKey);

        if (sessionData.isEmpty()) {
            log.warn("Session not found / expired for hashKey={}", sessionHashKey);
            return SessionStatus.EXPIRED;
        }

        String storedSessionId     = (String) sessionData.get("sessionId");
        String storedDeviceId      = (String) sessionData.get("deviceId");
        Integer storedTokenVersion = parseTokenVersion((String) sessionData.get("tokenVersion"));

        if (storedSessionId == null || storedDeviceId == null || storedTokenVersion == null) {
            log.warn("Missing session fields for subject {}", subjectId);
            return SessionStatus.INVALID;
        }

        if (!storedSessionId.equals(sessionId) ||
                !storedDeviceId.equals(deviceId) ||
                !storedTokenVersion.equals(tokenVersion)) {
            log.warn("Session mismatch → sessionId={}, deviceId={}, tokenVersion={}", sessionId, deviceId, tokenVersion);
            return SessionStatus.INVALID;
        }

        String mappedSubject = redisTemplate.opsForValue().get(sessionValueKey);
        if (mappedSubject == null || !mappedSubject.equals(subjectId)) {
            log.warn("Reverse mapping failed → key={}, expected={}, found={}", sessionValueKey, subjectId, mappedSubject);
            return SessionStatus.INVALID;
        }

        log.debug("Valid session → subjectId={}, sessionId={}, deviceId={}, tokenVersion={}", subjectId, sessionId, deviceId, tokenVersion);
        return SessionStatus.VALID;
    }


    // ------------------------------------------------------------
    // Private Helpers
    // ------------------------------------------------------------
    private boolean areRequiredFieldsPresent(String subjectId, String sessionId, String deviceId) {
        boolean ok = (subjectId != null && sessionId != null && deviceId != null);
        if (!ok) {
            log.warn("Missing fields → subjectId={}, sessionId={}, deviceId={}", subjectId, sessionId, deviceId);
        }
        return ok;
    }

    private String getSessionHashKey(String subjectId, String keyPrefix) {
        return keyPrefix + ":" + subjectId + ":session";
    }

    private String getSessionValueKey(String sessionId) {
        return "session:id:" + sessionId;
    }

    private Integer parseTokenVersion(String str) {
        if (str == null) return null;
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            log.error("Invalid tokenVersion in Redis → {}", str);
            return null;
        }
    }
}
