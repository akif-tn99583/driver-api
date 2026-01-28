package com.technonext.ridesharing.driverservice.exception;

import com.technonext.ridesharing.driverservice.constant.AppConstants;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.time.Instant;

@Getter
public class ResendCooldownException extends RuntimeException {

    public static final class Messages {
        public static final String RESEND_TOO_SOON = "Please wait before requesting a new OTP";

        // Private constructor to prevent instantiation
        private Messages() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    public static final class Codes {
        public static final String RESEND_COOLDOWN_ACTIVE = "RESEND_COOLDOWN_ACTIVE";

        // Private constructor to prevent instantiation
        private Codes() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    private final String entityName;
    private final String errorKey;
    private final HttpStatus status;
    private final String rateLimitType;
    private final long cooldownSeconds;
    private final Instant cooldownReset;

    public ResendCooldownException(String message, String rateLimitType,
                                   long cooldownSeconds, Instant cooldownReset) {
        this(message, AppConstants.ENTITY_RATE_LIMIT, Codes.RESEND_COOLDOWN_ACTIVE,
                HttpStatus.TOO_MANY_REQUESTS, rateLimitType, cooldownSeconds, cooldownReset);
    }

    public ResendCooldownException(String message, String entityName, String errorKey,
                                   HttpStatus status, String rateLimitType,
                                   long cooldownSeconds, Instant cooldownReset) {
        super(message);
        this.entityName = entityName;
        this.errorKey = errorKey;
        this.status = status;
        this.rateLimitType = rateLimitType;
        this.cooldownSeconds = cooldownSeconds;
        this.cooldownReset = cooldownReset;
    }
}