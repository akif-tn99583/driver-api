package com.technonext.ridesharing.driverservice.exception;

import com.technonext.ridesharing.driverservice.constant.AppConstants;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.GlobalErrorStatusDictionary;
import com.technonext.ridesharing.driverservice.model.dto.response.base.RateLimitInfo;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class RateLimitExceededException extends RuntimeException {

    public static final class Messages {
        public static final String RATE_LIMIT_EXCEEDED = GlobalErrorStatusDictionary.RATE_LIMIT_EXCEEDED.getMessage();
    }

    public static final class Codes {
        public static final String RATE_LIMIT_EXCEEDED = GlobalErrorStatusDictionary.RATE_LIMIT_EXCEEDED.getStatusCode();
    }

    private final String entityName;
    private final String errorKey;
    private final HttpStatus status;
    private final RateLimitInfo rateLimitInfo;

    public RateLimitExceededException(String message, String entityName, String errorKey, HttpStatus status, RateLimitInfo rateLimitInfo) {
        super(message);
        this.entityName = entityName;
        this.errorKey = errorKey;
        this.status = status;
        this.rateLimitInfo = rateLimitInfo;
    }

    public RateLimitExceededException(String message, String errorKey, RateLimitInfo rateLimitInfo) {
        this(message, AppConstants.ENTITY_RATE_LIMIT, errorKey, HttpStatus.TOO_MANY_REQUESTS, rateLimitInfo);
    }
}
