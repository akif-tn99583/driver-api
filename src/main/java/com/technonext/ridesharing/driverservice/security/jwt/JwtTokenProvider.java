package com.technonext.ridesharing.driverservice.security.jwt;

import com.technonext.ridesharing.driverservice.security.config.TokenProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.*;

@Component
@Log4j2
@RequiredArgsConstructor
public class JwtTokenProvider {

    // ---------------------------------------------------------------------
    //                              CLAIM KEYS
    // ---------------------------------------------------------------------
    private static final String CLAIM_SUBJECT_TYPE            = "sub_type";
    private static final String CLAIM_DEVICE_ID               = "device_id";
    private static final String CLAIM_SESSION_ID              = "sid";
    private static final String CLAIM_TOKEN_TYPE              = "token_type";
    private static final String CLAIM_TOKEN_VERSION           = "token_ver";
    private static final String CLAIM_ROLES                   = "roles";
    private static final String CLAIM_PENDING_REGISTRATION_ID = "pending_reg_id";

    // Token Types
    private static final String TOKEN_TYPE_REFRESH            = "refresh";

    private final TokenProperties tokenProperties;
    private SecretKey key;

    // ---------------------------------------------------------------------
    //                            INITIALIZATION
    // ---------------------------------------------------------------------
    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(tokenProperties.getSecretKey()));
    }

    private String buildToken(Map<String, Object> claims, String subject, Date issuedAt, Date expiry) {
        return Jwts.builder()
                .subject(subject)
                .issuedAt(issuedAt)
                .expiration(expiry)
                .claims(claims)
                .signWith(key)
                .compact();
    }

    private String buildTokenWithId(Map<String, Object> claims, String subject, Date issuedAt, Date expiry) {
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(subject)
                .issuedAt(issuedAt)
                .expiration(expiry)
                .claims(claims)
                .signWith(key)
                .compact();
    }

    // ---------------------------------------------------------------------
    //                           TOKEN CREATION
    // ---------------------------------------------------------------------
    public String createAccessToken(String subjectId,
                                    String subjectType,
                                    List<String> roles,
                                    String deviceId,
                                    String sessionId,
                                    int tokenVersion) {

        Date now = new Date();
        Date expiry = new Date(now.getTime() + tokenProperties.getAccessTokenExpiration());

        Map<String, Object> claims = new HashMap<>(8);
        claims.put(CLAIM_SUBJECT_TYPE, subjectType);
        claims.put(CLAIM_DEVICE_ID, deviceId);
        claims.put(CLAIM_SESSION_ID, sessionId);
        claims.put(CLAIM_ROLES, roles);
        claims.put(CLAIM_TOKEN_VERSION, tokenVersion);

        return buildTokenWithId(claims, subjectId, now, expiry);
    }

    public String createRefreshToken(String subjectId, String subjectType, String sessionId, int tokenVersion, String deviceId) {

        Date now = new Date();
        Date expiry = new Date(now.getTime() + tokenProperties.getRefreshTokenExpiration());

        Map<String, Object> claims = new HashMap<>(4);
        claims.put(CLAIM_SUBJECT_TYPE, subjectType);
        claims.put(CLAIM_SESSION_ID, sessionId);
        claims.put(CLAIM_TOKEN_TYPE, TOKEN_TYPE_REFRESH);
        claims.put(CLAIM_TOKEN_VERSION, tokenVersion);
        claims.put(CLAIM_DEVICE_ID, deviceId);

        return buildTokenWithId(claims, subjectId, now, expiry);
    }

    public String createPendingRegistrationToken(String pendingId,
                                                 String subjectType,
                                                 String deviceId) {

        Date now = new Date();
        Date expiry = new Date(now.getTime() + tokenProperties.getAccessTokenExpiration());

        Map<String, Object> claims = new HashMap<>(4);
        claims.put(CLAIM_PENDING_REGISTRATION_ID, pendingId);
        claims.put(CLAIM_SUBJECT_TYPE, subjectType);
        claims.put(CLAIM_DEVICE_ID, deviceId);

        return buildToken(claims, pendingId, now, expiry);
    }

    // ---------------------------------------------------------------------
    //                          TOKEN VALIDATION
    // ---------------------------------------------------------------------
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Invalid JWT: {}", e.getMessage());
            return false;
        }
    }

    public boolean isTemporaryToken(String token) {
        return getAllClaims(token).containsKey(CLAIM_PENDING_REGISTRATION_ID);
    }

    private Claims getAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // ---------------------------------------------------------------------
    //                          CLAIM EXTRACTORS
    // ---------------------------------------------------------------------
    public String getSubjectIdFromToken(String token) {
        return getAllClaims(token).getSubject();
    }

    public String getSubjectTypeFromToken(String token) {
        return getAllClaims(token).get(CLAIM_SUBJECT_TYPE, String.class);
    }

    public String getDeviceIdFromToken(String token) {
        return getAllClaims(token).get(CLAIM_DEVICE_ID, String.class);
    }

    public String getSessionIdFromToken(String token) {
        return getAllClaims(token).get(CLAIM_SESSION_ID, String.class);
    }

    public String getJwtIdFromToken(String token) {
        return getAllClaims(token).getId();
    }

    public Integer getTokenVersionFromToken(String token) {
        return getAllClaims(token).get(CLAIM_TOKEN_VERSION, Integer.class);
    }

    public String getTokenTypeFromToken(String token) {
        return getAllClaims(token).get(CLAIM_TOKEN_TYPE, String.class);
    }

    public String getPendingRegistrationIdFromToken(String token) {
        return getAllClaims(token).get(CLAIM_PENDING_REGISTRATION_ID, String.class);
    }

    public Date getExpirationFromToken(String token) {
        return getAllClaims(token).getExpiration();
    }

    @SuppressWarnings("unchecked")
    public List<SimpleGrantedAuthority> getAuthoritiesFromToken(String token) {
        List<String> roles = getAllClaims(token).get(CLAIM_ROLES, List.class);
        if (roles == null || roles.isEmpty()) return Collections.emptyList();

        return roles.stream()
                .map(SimpleGrantedAuthority::new)
                .toList();
    }
}
