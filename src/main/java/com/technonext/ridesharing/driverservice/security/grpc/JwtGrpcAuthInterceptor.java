package com.technonext.ridesharing.driverservice.security.grpc;

import com.technonext.ridesharing.driverservice.constant.statusdictionary.AuthStatusDictionary;
import com.technonext.ridesharing.driverservice.model.enums.SessionStatus;
import com.technonext.ridesharing.driverservice.model.enums.UserType;
import com.technonext.ridesharing.driverservice.security.constants.AuthorityConstants;
import com.technonext.ridesharing.driverservice.security.jwt.DriverUserDetails;
import com.technonext.ridesharing.driverservice.security.jwt.JwtTokenProvider;
import com.technonext.ridesharing.driverservice.security.util.TokenValidationUtil;
import io.grpc.*;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import static com.technonext.ridesharing.driverservice.constant.AppConstants.DRIVER_KEY_PREFIX;
import static com.technonext.ridesharing.driverservice.constant.AppConstants.USER_KEY_PREFIX;

@Log4j2
@RequiredArgsConstructor
public class JwtGrpcAuthInterceptor implements ServerInterceptor {

    private static final Metadata.Key<String> AUTHORIZATION =
            Metadata.Key.of("Authorization", Metadata.ASCII_STRING_MARSHALLER);

    private final JwtTokenProvider jwtTokenProvider;
    private final TokenValidationUtil tokenValidationUtil;

    private static final Map<String, Predicate<List<SimpleGrantedAuthority>>> METHOD_PERMISSIONS = new HashMap<>();

    static {
        METHOD_PERMISSIONS.put(
                "com.technonext.ridesharing.UserService/FindNearbyDrivers",
                authorities -> hasRole(authorities, AuthorityConstants.ROLE_USER)
        );
        METHOD_PERMISSIONS.put(
                "com.technonext.ridesharing.DriverService/UpdateLocation",
                authorities -> hasRole(authorities, AuthorityConstants.ROLE_DRIVER)
        );
    }

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
            ServerCall<ReqT, RespT> call,
            Metadata headers,
            ServerCallHandler<ReqT, RespT> next
    ) {

        String methodName = call.getMethodDescriptor().getFullMethodName();
        log.debug("Intercepting gRPC call to: {}", methodName);

        if (!requiresAuthorization(methodName)) {
            return next.startCall(call, headers);
        }

        try {
            String token = extractToken(headers);
            if (!StringUtils.hasText(token)) {
                throw Status.UNAUTHENTICATED
                        .withDescription(AuthStatusDictionary.MISSING_TOKEN.getMessage())
                        .asRuntimeException();
            }

            // Validate JWT
            try {
                jwtTokenProvider.validateToken(token);
            } catch (ExpiredJwtException e) {
                throw Status.UNAUTHENTICATED
                        .withDescription(AuthStatusDictionary.ACCESS_TOKEN_EXPIRED.getMessage())
                        .asRuntimeException();
            } catch (JwtException e) {
                throw Status.UNAUTHENTICATED
                        .withDescription(AuthStatusDictionary.INVALID_TOKEN.getMessage())
                        .asRuntimeException();
            }

            // Extract claims
            String subjectId = jwtTokenProvider.getSubjectIdFromToken(token);
            String subjectType = jwtTokenProvider.getSubjectTypeFromToken(token);
            String sessionId = jwtTokenProvider.getSessionIdFromToken(token);
            String deviceId = jwtTokenProvider.getDeviceIdFromToken(token);
            String jwtId = jwtTokenProvider.getJwtIdFromToken(token);
            int tokenVersion = jwtTokenProvider.getTokenVersionFromToken(token);
            List<SimpleGrantedAuthority> authorities = jwtTokenProvider.getAuthoritiesFromToken(token);

            if (!StringUtils.hasText(subjectType)) {
                throw Status.UNAUTHENTICATED
                        .withDescription("Missing subject type in token")
                        .asRuntimeException();
            }

            // ADMIN skip session/blacklist checks
            if (UserType.ADMIN.name().equalsIgnoreCase(subjectType)) {
                setAuthentication(subjectId, subjectType, deviceId, sessionId, jwtId, tokenVersion, authorities, token);
                return next.startCall(call, headers);
            }

            // Determine key prefix
            String keyPrefix = switch (subjectType.toUpperCase()) {
                case "USER" -> USER_KEY_PREFIX;
                case "DRIVER" -> DRIVER_KEY_PREFIX;
                default -> throw Status.UNAUTHENTICATED
                        .withDescription("Unsupported subject type: " + subjectType)
                        .asRuntimeException();
            };

            // Check blacklist
            if (tokenValidationUtil.isTokenBlacklisted(jwtId, keyPrefix)) {
                throw Status.UNAUTHENTICATED
                        .withDescription(AuthStatusDictionary.TOKEN_BLACKLISTED.getMessage())
                        .asRuntimeException();
            }

            // Check session
            SessionStatus sessionStatus =
                    tokenValidationUtil.getSessionStatus(subjectId, sessionId, deviceId, tokenVersion, keyPrefix);

            switch (sessionStatus) {
                case EXPIRED -> throw Status.UNAUTHENTICATED
                        .withDescription(AuthStatusDictionary.SESSION_EXPIRED.getMessage())
                        .asRuntimeException();
                case INVALID -> throw Status.UNAUTHENTICATED
                        .withDescription(AuthStatusDictionary.SESSION_CONFLICT.getMessage())
                        .asRuntimeException();
                case VALID -> {
                    // continue
                }
            }

            // Check method-level permission
            if (!hasPermission(methodName, authorities)) {
                throw Status.PERMISSION_DENIED
                        .withDescription("User lacks permission to access this method")
                        .asRuntimeException();
            }

            // Set authentication
            setAuthentication(subjectId, subjectType, deviceId, sessionId, jwtId, tokenVersion, authorities, token);

            // Forward listener with SecurityContext cleanup
            return new ForwardingServerCallListener.SimpleForwardingServerCallListener<ReqT>(
                    next.startCall(call, headers)
            ) {
                @Override
                public void onComplete() {
                    SecurityContextHolder.clearContext();
                    super.onComplete();
                }

                @Override
                public void onCancel() {
                    SecurityContextHolder.clearContext();
                    super.onCancel();
                }
            };

        } catch (StatusRuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error during gRPC authentication", e);
            throw Status.INTERNAL
                    .withDescription("Internal authentication error")
                    .asRuntimeException();
        }
    }

    private void setAuthentication(String subjectId, String subjectType, String deviceId, String sessionId,
                                   String jwtId, int tokenVersion, List<SimpleGrantedAuthority> authorities, String token) {
        DriverUserDetails userDetails = new DriverUserDetails(
                subjectId, subjectType, deviceId, sessionId, jwtId, tokenVersion, authorities
        );
        JwtGrpcAuthenticationToken authentication =
                new JwtGrpcAuthenticationToken(userDetails, authorities, token);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    private String extractToken(Metadata headers) {
        String authHeader = headers.get(AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    private boolean requiresAuthorization(String methodName) {
        return METHOD_PERMISSIONS.containsKey(methodName);
    }

    private boolean hasPermission(String methodName, List<SimpleGrantedAuthority> authorities) {
        Predicate<List<SimpleGrantedAuthority>> check = METHOD_PERMISSIONS.get(methodName);
        return check != null && check.test(authorities);
    }

    private static boolean hasRole(List<SimpleGrantedAuthority> authorities, String role) {
        return authorities.stream().anyMatch(auth -> auth.getAuthority().equals(role));
    }
}
