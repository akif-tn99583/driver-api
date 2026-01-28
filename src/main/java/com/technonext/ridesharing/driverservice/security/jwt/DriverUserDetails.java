package com.technonext.ridesharing.driverservice.security.jwt;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

/**
 * Custom UserDetails implementation for Drivers/Riders.
 * Integrates with JWT-based authentication.
 */
@Getter
public class DriverUserDetails implements UserDetails {

    private final String subjectId;            // User/Driver ID
    private final String subjectType;          // e.g., DRIVER or USER
    private final String deviceId;             // Device ID
    private final String sessionId;            // Session ID
    private final Integer tokenVersion;        // Token version for optional invalidation
    private final String jwtId;
    private final Collection<? extends GrantedAuthority> authorities;

    private static final String EMPTY_PASSWORD = "";

    public DriverUserDetails(
            String subjectId,
            String subjectType,
            String deviceId,
            String sessionId,
            String jwtId,
            Integer tokenVersion,
            Collection<? extends GrantedAuthority> authorities) {
        this.subjectId = subjectId;
        this.subjectType = subjectType;
        this.deviceId = deviceId;
        this.sessionId = sessionId;
        this.jwtId = jwtId;
        this.tokenVersion = tokenVersion;
        this.authorities = authorities;
    }

    /**
     * Spring Security uses this as the "username" for authentication purposes.
     * In our case, we map it to subjectId.
     */
    @Override
    public String getUsername() {
        return subjectId;
    }

    /**
     * Password is not used in OTP or JWT-based authentication.
     */
    @Override
    public String getPassword() {
        return EMPTY_PASSWORD;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // Customize if needed
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // Customize if needed
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Customize if needed
    }

    @Override
    public boolean isEnabled() {
        return true; // Customize if needed
    }

    /**
     * Returns authorities/roles assigned to the user.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    /**
     * Optional: utility method for role checks in code
     */
    public boolean hasRole(String role) {
        return authorities.stream().anyMatch(auth -> auth.getAuthority().equals(role));
    }
}
