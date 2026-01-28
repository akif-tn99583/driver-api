package com.technonext.ridesharing.driverservice.model.dto.response.base;

import com.technonext.ridesharing.driverservice.util.DateTimeUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

import static com.technonext.ridesharing.driverservice.constant.AppConstants.SECONDS;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RateLimitInfo {
    private String type;             // Rate limit key type (e.g., deviceId, identifier)
    private int limit;               // Maximum number of requests allowed
    private int currentCount;        // Current number of requests in the window
    private int remaining;           // Number of requests remaining in the current window
    private boolean inCooldown;      // Whether the client is in cooldown period
    private long cooldownTime;       // Cooldown time duration in seconds
    private long retryAfter;         // retry after seconds
    private String cooldownReset;    // ISO timestamp when cooldown ends
    private String windowReset;      // ISO timestamp when sliding window resets

    // Getters, setters, and builder pattern omitted for brevity

    /**
     * Creates a RateLimitInfo instance for normal (not exceeded) state.
     *
     * @param limit       max allowed requests
     * @param remaining   remaining requests
     * @param windowReset window reset time
     * @return RateLimitInfo object
     */
    public static RateLimitInfo create(int limit, int remaining, Instant windowReset) {
        return RateLimitInfo.builder()
                .limit(limit)
                .remaining(remaining)
                .windowReset(DateTimeUtils.convertToIsoTimestamp(windowReset))
                .inCooldown(false)
                .build();
    }

    /**
     * Creates a RateLimitInfo instance when rate limit is exceeded.
     *
     * @param type               rate limit type (e.g., DEVICE_ID)
     * @param limit              max allowed requests
     * @param currentCount       current request count
     * @param remaining          remaining requests (typically 0)
     * @param inCooldown         whether cooldown is active
     * @param cooldownTimeSeconds cooldown duration in seconds
     * @param cooldownReset      cooldown reset time
     * @param windowReset        window reset time
     * @return RateLimitInfo object
     */
    public static RateLimitInfo exceeded(String type, int limit, int currentCount, int remaining,
                                         boolean inCooldown, long cooldownTimeSeconds,
                                         Instant cooldownReset, Instant windowReset) {
        long nowEpoch = Instant.now().getEpochSecond();
        long retryAfterSeconds = cooldownReset.getEpochSecond() > nowEpoch
                ? cooldownReset.getEpochSecond() - nowEpoch
                : 0;

        return RateLimitInfo.builder()
                .type(type)
                .limit(limit)
                .currentCount(currentCount)
                .remaining(remaining)
                .inCooldown(inCooldown)
                .cooldownTime(cooldownTimeSeconds)
                .retryAfter(retryAfterSeconds)
                .cooldownReset(DateTimeUtils.convertToIsoTimestamp(cooldownReset))
                .windowReset(DateTimeUtils.convertToIsoTimestamp(windowReset))
                .build();
    }

}

