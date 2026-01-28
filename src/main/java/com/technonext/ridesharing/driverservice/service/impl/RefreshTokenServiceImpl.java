package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.constant.statusdictionary.AuthStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.ConfigurationException;
import com.technonext.ridesharing.driverservice.exception.TokenException;
import com.technonext.ridesharing.driverservice.model.dto.internal.ClientInfo;
import com.technonext.ridesharing.driverservice.model.dto.response.RefreshTokenResponse;
import com.technonext.ridesharing.driverservice.model.enums.AuditEventType;
import com.technonext.ridesharing.driverservice.model.enums.SessionStatus;
import com.technonext.ridesharing.driverservice.model.enums.TokenType;
import com.technonext.ridesharing.driverservice.model.enums.UserType;
import com.technonext.ridesharing.driverservice.security.config.TokenProperties;
import com.technonext.ridesharing.driverservice.security.jwt.JwtTokenProvider;
import com.technonext.ridesharing.driverservice.security.util.HashingUtils;
import com.technonext.ridesharing.driverservice.security.util.TokenValidationUtil;
import com.technonext.ridesharing.driverservice.service.AuditService;
import com.technonext.ridesharing.driverservice.service.RefreshTokenService;
import com.technonext.ridesharing.driverservice.util.AuthoritiesUtil;
import com.technonext.ridesharing.driverservice.util.ClientInfoUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

import static com.technonext.ridesharing.driverservice.constant.AppConstants.DRIVER_KEY_PREFIX;

@Service
@Log4j2
@RequiredArgsConstructor
@Transactional
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final JwtTokenProvider jwtTokenProvider;
    private final RedisTemplate<String, String> redisTemplate;
    private final TokenProperties tokenProperties;
    private final HashingUtils hashingUtils;
    private final AuditService auditService;
    private final TokenValidationUtil tokenValidationUtil;

    private String refreshKey(String driverId) {
        return DRIVER_KEY_PREFIX + ":" + driverId + ":refresh-hash";
    }

    @Override
    public RefreshTokenResponse refreshAccessToken(String refreshToken) throws TokenException {
        try {
            // -----------------------------
            // Step 1: Validate token format and type
            // -----------------------------
            ClientInfo clientInfo = ClientInfoUtils.getClientInfo();

            String ipAddress = clientInfo.getIpAddress();
            String userAgent = clientInfo.getUserAgent();

            log.debug("Resolved IP={}, UA={}", ipAddress, userAgent);

            validateRefreshToken(refreshToken);
            validateTokenType(refreshToken);
            validateSubjectType(refreshToken);

            // -----------------------------
            // Step 2: Extract token claims
            // -----------------------------
            String subjectId  = jwtTokenProvider.getSubjectIdFromToken(refreshToken);
            String sessionId  = jwtTokenProvider.getSessionIdFromToken(refreshToken);
            String deviceId   = jwtTokenProvider.getDeviceIdFromToken(refreshToken);
            int tokenVersion  = jwtTokenProvider.getTokenVersionFromToken(refreshToken);

            // -----------------------------
            // Step 3: Validate session
            // -----------------------------
            SessionStatus sessionStatus = tokenValidationUtil.getSessionStatus(
                    subjectId, sessionId, deviceId, tokenVersion, DRIVER_KEY_PREFIX
            );

            switch (sessionStatus) {
                case INVALID:
                    throw new TokenException(
                            AuthStatusDictionary.SESSION_INVALID.getMessage(),
                            AuthStatusDictionary.SESSION_INVALID.getStatusCode()
                    );
                case EXPIRED:
                    throw new TokenException(
                            AuthStatusDictionary.SESSION_EXPIRED.getMessage(),
                            AuthStatusDictionary.SESSION_EXPIRED.getStatusCode()
                    );
                case VALID:
                    // session is valid, proceed
                    break;
            }

            // -----------------------------
            // Step 4: Prevent refresh token reuse
            // -----------------------------
            validateRefreshTokenReuse(subjectId, refreshToken, ipAddress, userAgent);

            // -----------------------------
            // Step 5: Generate new tokens
            // -----------------------------
            List<String> authorities = AuthoritiesUtil.getAuthorities(UserType.DRIVER.name());
            String newAccessToken  = generateAccessToken(subjectId, sessionId, deviceId, tokenVersion, authorities);
            auditToken(newAccessToken, TokenType.ACCESS, ipAddress, userAgent);
            String newRefreshToken = generateRefreshToken(subjectId, sessionId, deviceId, tokenVersion);
            auditToken(refreshToken, TokenType.REFRESH, ipAddress, userAgent);

            // -----------------------------
            // Step 6: Rotate refresh token in Redis
            // -----------------------------
            rotateRefreshToken(subjectId, newRefreshToken);
            log.info("Refresh token rotated successfully for driver {}", subjectId);

            // -----------------------------
            // Step 7: Return response
            // -----------------------------
            return RefreshTokenResponse.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .build();

        } catch (ConfigurationException e) {
            log.error("Configuration error while refreshing token: {}", e.getMessage(), e);
            throw new TokenException(
                    AuthStatusDictionary.CONFIGURATION_ERROR.getMessage(),
                    AuthStatusDictionary.CONFIGURATION_ERROR.getStatusCode()
            );
        }
    }

    private String generateAccessToken(String subjectId, String sessionId, String deviceId, int tokenVersion, List<String> authorities) {
        String accessToken = jwtTokenProvider.createAccessToken(subjectId, UserType.DRIVER.name(), authorities, deviceId, sessionId, tokenVersion);
        return accessToken;
    }

    private String generateRefreshToken(String subjectId, String sessionId, String deviceId, int tokenVersion) {
        String refreshToken = jwtTokenProvider.createRefreshToken(subjectId, UserType.DRIVER.name(), sessionId, tokenVersion, deviceId);
        return refreshToken;
    }

    private void auditToken(String token, TokenType type, String ipAddress, String userAgent) {
        auditService.auditTokenAsync(token, AuditEventType.TOKEN_REFRESHED, type, ipAddress, userAgent);
    }

    @Override
    public void revokeRefreshToken(String driverId, String sessionId) {
        redisTemplate.delete("session:" + sessionId);
        redisTemplate.delete(refreshKey(driverId));
    }

    @Override
    public String hashToken(String token) throws ConfigurationException {
        return hashingUtils.hashSecretBase(token, "SHA-256");
    }

    @Override
    public void  storeRefreshTokenHash(String driverId, String refreshToken) throws ConfigurationException {
        String hash = hashToken(refreshToken);
        redisTemplate.opsForValue().set(refreshKey(driverId), hash, Duration.ofMillis(tokenProperties.getRefreshTokenExpiration()));
    }

    private void validateRefreshToken(String refreshToken) throws TokenException {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new TokenException(
                    AuthStatusDictionary.REFRESH_TOKEN_EXPIRED.getMessage(),
                    AuthStatusDictionary.REFRESH_TOKEN_EXPIRED.getStatusCode()
            );
        }
    }

    private void validateTokenType(String refreshToken) throws TokenException {
        String tokenType = jwtTokenProvider.getTokenTypeFromToken(refreshToken);

        if (!TokenType.REFRESH.toString().toLowerCase().equals(tokenType)) {
            throw new TokenException(
                    AuthStatusDictionary.INVALID_TOKEN_TYPE.getMessage(),
                    AuthStatusDictionary.INVALID_TOKEN_TYPE.getStatusCode()
            );
        }
    }

    private void validateRefreshTokenReuse(String driverId, String refreshToken, String ipAddress, String userAgent) throws ConfigurationException, TokenException {

        String storedHash = redisTemplate.opsForValue().get(refreshKey(driverId));
        String receivedHash = hashToken(refreshToken);

        if (!Objects.equals(storedHash, receivedHash)) {

            auditService.auditTokenAsync(refreshToken, AuditEventType.REFRESH_REUSED, TokenType.REFRESH, ipAddress, userAgent);

            throw new TokenException(
                    AuthStatusDictionary.REFRESH_REUSED.getMessage(),
                    AuthStatusDictionary.REFRESH_REUSED.getStatusCode()
            );
        }
    }

    public void validateSubjectType(String refreshToken) throws TokenException {
        String subjectType = jwtTokenProvider.getSubjectTypeFromToken(refreshToken);

        // Only allow DRIVER
        if (!UserType.DRIVER.name().equals(subjectType)) {
            throw new TokenException(
                    AuthStatusDictionary.INVALID_TOKEN_TYPE.getMessage(),
                    AuthStatusDictionary.INVALID_TOKEN_TYPE.getStatusCode()
            );
        }
    }


    private void rotateRefreshToken(String driverId, String newRefreshToken) throws ConfigurationException {

        String hash = hashToken(newRefreshToken);

        Duration ttl = Duration.ofMillis(tokenProperties.getRefreshTokenExpiration());

        redisTemplate.opsForValue().set(refreshKey(driverId), hash, ttl);

        log.info("Rotated refresh token hash for driver {} with TTL {} ms", driverId, ttl.toMillis());
    }
}

