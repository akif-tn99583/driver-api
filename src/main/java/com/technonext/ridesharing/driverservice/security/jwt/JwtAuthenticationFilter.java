package com.technonext.ridesharing.driverservice.security.jwt;

import com.technonext.ridesharing.driverservice.constant.statusdictionary.AuthStatusDictionary;
import com.technonext.ridesharing.driverservice.model.enums.SessionStatus;
import com.technonext.ridesharing.driverservice.model.enums.UserType;
import com.technonext.ridesharing.driverservice.security.constants.SecurityConstants;
import com.technonext.ridesharing.driverservice.security.util.TokenValidationUtil;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

import static com.technonext.ridesharing.driverservice.constant.AppConstants.*;

@Log4j2
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final TokenValidationUtil tokenValidationUtil;

    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, TokenValidationUtil tokenValidationUtil) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.tokenValidationUtil = tokenValidationUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // Skip public endpoints
        if (SecurityConstants.isPublicUrl(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String jwt = extractJwt(request);
        if (!StringUtils.hasText(jwt)) {
            unauthorized(response, "MISSING_TOKEN");
            return;
        }

        try {
            authenticate(jwt, response);
        } catch (ExpiredJwtException ex) {
            unauthorized(response, "EXPIRED_TOKEN");
            return;
        } catch (JwtException ex) {
            unauthorized(response, "INVALID_TOKEN");
            return;
        } catch (InvalidBearerTokenException ex) {
            log.error("Unexpected authentication error", ex);
            return;
        } catch (Exception ex) {
            log.error("Unexpected authentication error", ex);
            unauthorized(response, "SESSION_INVALID");
            return;
        }

        filterChain.doFilter(request, response);
    }

    // ----------------------------------------------------------------
    //                     AUTHENTICATION LOGIC
    // ----------------------------------------------------------------
    private void authenticate(String jwt, HttpServletResponse response) {

        // 1️⃣ Validate signature + expiration for all users
        jwtTokenProvider.validateToken(jwt);

        // 2️⃣ Extract claims
        String subjectId = jwtTokenProvider.getSubjectIdFromToken(jwt);
        String subjectType = jwtTokenProvider.getSubjectTypeFromToken(jwt);
        String sessionId = jwtTokenProvider.getSessionIdFromToken(jwt);
        String deviceId = jwtTokenProvider.getDeviceIdFromToken(jwt);
        String jwtId = jwtTokenProvider.getJwtIdFromToken(jwt);
        Integer tokenVersion = jwtTokenProvider.getTokenVersionFromToken(jwt);
        List<SimpleGrantedAuthority> authorities = jwtTokenProvider.getAuthoritiesFromToken(jwt);

        // ADMIN: skip blacklist/session checks
        if (UserType.ADMIN.name().equalsIgnoreCase(subjectType)) {
            log.debug("Authenticated admin (signature validated only)");
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(subjectId, null, authorities)
            );
            return;
        }

        if (!StringUtils.hasText(subjectType)) {
            throw new JwtException("Missing subject type in token");
        }

        // Determine key prefix
        String keyPrefix;
        if (UserType.USER.name().equalsIgnoreCase(subjectType)) {
            keyPrefix = USER_KEY_PREFIX;
        } else if (UserType.DRIVER.name().equalsIgnoreCase(subjectType)) {
            keyPrefix = DRIVER_KEY_PREFIX;
        } else {
            throw new JwtException("Unsupported subject type: " + subjectType);
        }

        // 3️⃣ Validate blacklist and session
        if (tokenValidationUtil.isTokenBlacklisted(jwtId, keyPrefix)) {
            unauthorized(response, "TOKEN_BLACKLISTED");
            throw new InvalidBearerTokenException("TOKEN_BLACKLISTED");
        }

        SessionStatus sessionStatus = tokenValidationUtil.getSessionStatus(
                subjectId, sessionId, deviceId, tokenVersion, keyPrefix
        );

        switch (sessionStatus) {
            case EXPIRED -> {
                unauthorized(response, "SESSION_EXPIRED");
                throw new InvalidBearerTokenException("SESSION_EXPIRED");
            }
            case INVALID -> {
                unauthorized(response, "SESSION_INVALID");
                throw new InvalidBearerTokenException("SESSION_INVALID");
            }
            case VALID -> {
                break;
            }
        }


        // 4️⃣ Create Authentication
        DriverUserDetails userDetails = new DriverUserDetails(
                subjectId, subjectType, deviceId, sessionId, jwtId, tokenVersion, authorities
        );

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userDetails, null, authorities)
        );

        log.debug("Authenticated {}={} session={} jti={}", subjectType, subjectId, sessionId, jwtId);
    }

    // ----------------------------------------------------------------
    //                            UTIL
    // ----------------------------------------------------------------
    private String extractJwt(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    private void unauthorized(HttpServletResponse response, String reason) {
        AuthStatusDictionary status;

        response.setStatus(HttpStatus.UNAUTHORIZED.value());

        switch (reason) {
            case "MISSING_TOKEN" -> status = AuthStatusDictionary.MISSING_TOKEN;
            case "TOKEN_BLACKLISTED" -> status = AuthStatusDictionary.TOKEN_BLACKLISTED;
            case "INVALID_TOKEN" -> status = AuthStatusDictionary.INVALID_TOKEN;
            case "EXPIRED_TOKEN" -> status = AuthStatusDictionary.ACCESS_TOKEN_EXPIRED;
            case "SESSION_EXPIRED" -> status = AuthStatusDictionary.SESSION_EXPIRED;
            case "SESSION_INVALID" -> status = AuthStatusDictionary.SESSION_INVALID;
            default -> status = AuthStatusDictionary.INVALID_TOKEN; // fallback
        }

        response.setHeader("X-Auth-Error-Code", status.getStatusCode());
        response.setHeader("X-Auth-Error-Message", status.getMessage());

        // Prevent caching and body
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Pragma", "no-cache");
        response.setContentLength(0); // ensures no JSON is sent

        log.warn("Unauthorized request: {}", reason);

    }


    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return false;
    }
}
