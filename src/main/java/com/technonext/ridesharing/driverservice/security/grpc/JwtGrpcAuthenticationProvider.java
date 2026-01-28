package com.technonext.ridesharing.driverservice.security.grpc;

import com.technonext.ridesharing.driverservice.security.jwt.DriverUserDetails;
import com.technonext.ridesharing.driverservice.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

@RequiredArgsConstructor
public class JwtGrpcAuthenticationProvider implements AuthenticationProvider {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        // Already authenticated
        if (authentication instanceof JwtGrpcAuthenticationToken tokenAuth && tokenAuth.isAuthenticated()) {
            return tokenAuth;
        }

        // Extract token string from principal or credentials
        String token = extractToken(authentication);
        if (token == null || token.isBlank()) {
            throw new BadCredentialsException("No JWT token provided");
        }

        // Validate token signature + expiration
        if (!jwtTokenProvider.validateToken(token)) {
            throw new BadCredentialsException("Invalid JWT token");
        }

        // Extract claims
        String subjectId = jwtTokenProvider.getSubjectIdFromToken(token);
        String subjectType = jwtTokenProvider.getSubjectTypeFromToken(token);
        String deviceId = jwtTokenProvider.getDeviceIdFromToken(token);
        String sessionId = jwtTokenProvider.getSessionIdFromToken(token);
        String jwtId = jwtTokenProvider.getJwtIdFromToken(token);
        Integer tokenVersion = jwtTokenProvider.getTokenVersionFromToken(token);
        List<SimpleGrantedAuthority> authorities = jwtTokenProvider.getAuthoritiesFromToken(token);

        // Build user details
        DriverUserDetails userDetails = new DriverUserDetails(
                subjectId,
                subjectType,
                deviceId,
                sessionId,
                jwtId,
                tokenVersion,
                authorities
        );

        // Return authenticated token
        return new JwtGrpcAuthenticationToken(userDetails, authorities, token);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return JwtGrpcAuthenticationToken.class.isAssignableFrom(authentication);
    }

    // ---------------------- HELPER ----------------------
    private String extractToken(Authentication authentication) {
        if (authentication == null) return null;

        if (authentication.getPrincipal() instanceof String principal) {
            return principal;
        }

        if (authentication.getCredentials() instanceof String credentials) {
            return credentials;
        }

        return null;
    }
}
