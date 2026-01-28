package com.technonext.ridesharing.driverservice.model.enums;

/**
 * Represents all security-critical audit events for token lifecycle,
 * refresh token safety, and validation failures.
 */
public enum AuditEventType {

    // ===========================
    // TOKEN LIFECYCLE EVENTS
    // ===========================

    /** A new access or refresh token was generated. */
    TOKEN_ISSUED,

    /** A refresh token was exchanged for a new access token. */
    TOKEN_REFRESHED,

    /** A token was blacklisted due to logout or invalidation. */
    TOKEN_BLACKLISTED,

    /** A token was explicitly revoked due to logout or security policy. */
    TOKEN_REVOKED,


    // ===========================
    // REFRESH TOKEN SAFETY
    // ===========================

    /** Refresh token rotated after valid usage (new hash stored). */
    REFRESH_ROTATED,

    /** A reused refresh token was detected (token replay attack). */
    REFRESH_REUSED,

    /** Token hash mismatch detected (possible tampering). */
    REFRESH_MISMATCH,


    // ===========================
    // SECURITY VALIDATION EVENTS
    // ===========================

    /** Token is structurally valid but refers to stale session or old token version. */
    TOKEN_STALE,

    /** Token failed validation due to signature or expired claims. */
    TOKEN_INVALID,

    /** Serious incident: stolen/replayed/malicious token detected. */
    TOKEN_COMPROMISED
}
