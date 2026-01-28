package com.technonext.ridesharing.driverservice.aspect;

import com.technonext.ridesharing.driverservice.annotation.RateLimit;
import com.technonext.ridesharing.driverservice.config.properties.RateLimitProperties;
import com.technonext.ridesharing.driverservice.exception.RateLimitExceededException;
import com.technonext.ridesharing.driverservice.exception.ResendCooldownException;
import com.technonext.ridesharing.driverservice.model.dto.request.AuthenticationIdentifier;
import com.technonext.ridesharing.driverservice.model.dto.response.base.RateLimitInfo;
import com.technonext.ridesharing.driverservice.model.enums.RateLimitType;
import lombok.extern.log4j.Log4j2;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static com.technonext.ridesharing.driverservice.constant.AppConstants.*;

@Aspect
@Component
@Log4j2
public class RateLimitAspect {
    private static final String RATE_LIMIT_SCRIPT_PATH = "scripts/rate_limit_redis7.lua";

    private final RateLimitProperties rateLimitProperties;
    private final StringRedisTemplate redisTemplate;
    private final RedisScript<List<Long>> rateLimitScript;

    public RateLimitAspect(RateLimitProperties rateLimitProperties, StringRedisTemplate redisTemplate) {
        this.rateLimitProperties = rateLimitProperties;
        this.redisTemplate = redisTemplate;
        this.rateLimitScript = loadScript();
    }

    @SuppressWarnings("unchecked")
    private RedisScript<List<Long>> loadScript() {
        try {
            ClassPathResource resource = new ClassPathResource(RATE_LIMIT_SCRIPT_PATH);
            if (!resource.exists()) {
                log.warn("Script not found: {}", RATE_LIMIT_SCRIPT_PATH);
                return null;
            }
            DefaultRedisScript<List<Long>> script = new DefaultRedisScript<>();
            script.setLocation(resource);
            script.setResultType((Class<List<Long>>) (Class<?>) List.class);
            log.info("Loaded rate limit script: {}", RATE_LIMIT_SCRIPT_PATH);
            return script;
        } catch (Exception e) {
            log.error("Failed to load rate limit script: {}", RATE_LIMIT_SCRIPT_PATH, e);
            return null;
        }
    }

    @Around("@annotation(com.technonext.ridesharing.driverservice.annotation.RateLimit)")
    public Object enforceRateLimit(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        RateLimit rateLimitAnnotation = method.getAnnotation(RateLimit.class);
        if (rateLimitAnnotation == null) return joinPoint.proceed();

        AuthenticationIdentifier request = extractAuthRequest(joinPoint.getArgs());
        if (request == null) {
            log.warn("Rate limit annotation applied to method without AuthenticationIdentifier parameter");
            return joinPoint.proceed();
        }

        RateLimitConfig config = buildRateLimitConfig(rateLimitAnnotation);
        log.debug("Rate limit config for method {}: {}", method.getName(), config);

        for (RateLimitType type : rateLimitAnnotation.types()) {
            enforceSlidingWindowRateLimit(type, request, config);
        }

        return joinPoint.proceed();
    }

    private AuthenticationIdentifier extractAuthRequest(Object[] args) {
        return Arrays.stream(args)
                .filter(AuthenticationIdentifier.class::isInstance)
                .map(AuthenticationIdentifier.class::cast)
                .findFirst()
                .orElse(null);
    }

    private RateLimitConfig buildRateLimitConfig(RateLimit rateLimitAnnotation) {
        int maxRequests = rateLimitProperties.getMaxRequests() > 0
                ? rateLimitProperties.getMaxRequests()
                : rateLimitAnnotation.maxRequests();

        int timeWindowSeconds = rateLimitProperties.getTimeWindowSeconds() > 0
                ? rateLimitProperties.getTimeWindowSeconds()
                : rateLimitAnnotation.timeWindowSeconds();

        int cooldownSeconds = rateLimitProperties.getCoolDownSeconds() > 0
                ? rateLimitProperties.getCoolDownSeconds()
                : rateLimitAnnotation.cooldownSeconds();

        return new RateLimitConfig(maxRequests, timeWindowSeconds, cooldownSeconds);
    }

    private void enforceSlidingWindowRateLimit(RateLimitType type, AuthenticationIdentifier request,
                                               RateLimitConfig config) {
        String key = generateRateLimitKey(type, request);
        if (key == null) {
            log.warn("Unable to generate rate limit key for type: {}", type);
            return;
        }

        String lockKey = key + COOLDOWN_LOCK;
        String cooldownResetKey = key + COOLDOWN_RESET;
        long now = Instant.now().getEpochSecond();
        long windowStart = now - config.timeWindowSeconds();

        log.debug("Enforcing rate limit for key: {}, type: {}, now: {}, windowStart: {}",
                key, type, now, windowStart);

        try {
            List<Long> result = executeScript(key, lockKey, cooldownResetKey,
                    now, windowStart, config);
            processResult(result, type, config);

        } catch (RateLimitExceededException | ResendCooldownException e) {
            log.info("Rate limit violated for key: {}, type: {}, message: {}",
                    key, type, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.warn("Lua script failed for key: {}, using Java fallback: {}", key, e.getMessage());
            enforceRateLimitJavaFallback(type, request, config);
        }
    }

    private List<Long> executeScript(String key, String lockKey, String cooldownResetKey,
                                     long now, long windowStart, RateLimitConfig config) {
        if (rateLimitScript == null) {
            throw new RuntimeException("Rate limit script not available");
        }

        return redisTemplate.execute(
                rateLimitScript,
                List.of(key, lockKey, cooldownResetKey),
                String.valueOf(now),
                String.valueOf(windowStart),
                String.valueOf(config.maxRequests()),
                String.valueOf(config.cooldownSeconds()),
                String.valueOf(config.timeWindowSeconds())
        );
    }

    private void processResult(List<Long> result, RateLimitType type, RateLimitConfig config) {
        if (result == null || result.size() != 6) {
            log.error("Invalid script result: {}", result);
            throw new RuntimeException("Invalid script result: " + result);
        }

        boolean allowed = result.get(0) == 1;
        int currentCount = result.get(1).intValue();
        int remaining = result.get(2).intValue();
        boolean inCooldown = result.get(3) == 1;
        long cooldownReset = result.get(4);
        long windowReset = result.get(5);

        log.debug("Rate limit result for {}: allowed={}, currentCount={}, remaining={}, inCooldown={}, cooldownReset={}, windowReset={}",
                type, allowed, currentCount, remaining, inCooldown, cooldownReset, windowReset);

        if (!allowed) {
            // Check if this is a cooldown violation (resend too soon) vs rate limit exceeded
            if (inCooldown && currentCount < config.maxRequests()) {
                throw buildResendCooldownException(type.name(), config.cooldownSeconds(), cooldownReset);
            } else {
                throw buildRateLimitExceededException(
                        type.name(), config.maxRequests(), currentCount, remaining,
                        inCooldown, config.cooldownSeconds(), cooldownReset, windowReset);
            }
        }
    }

    private void enforceRateLimitJavaFallback(RateLimitType type, AuthenticationIdentifier request,
                                              RateLimitConfig config) {
        String key = generateRateLimitKey(type, request);
        String lockKey = key + COOLDOWN_LOCK;
        String cooldownResetKey = key + COOLDOWN_RESET;
        long now = Instant.now().getEpochSecond();
        long windowStart = now - config.timeWindowSeconds();

        log.debug("Using Java fallback for key: {}, type: {}", key, type);

        try {
            boolean cooldownJustExpired = false;

            // Check cooldown first
            if (redisTemplate.hasKey(lockKey)) {
                String cooldownResetStr = redisTemplate.opsForValue().get(cooldownResetKey);
                if (cooldownResetStr != null) {
                    long cooldownReset = Long.parseLong(cooldownResetStr);

                    log.debug("Cooldown check for key: {}, now: {}, cooldownReset: {}",
                            key, now, cooldownReset);

                    if (now >= cooldownReset) {
                        // Cooldown has expired, clean up
                        log.info("Cooldown expired for key: {}, cleaning up", key);
                        redisTemplate.delete(lockKey);
                        redisTemplate.delete(cooldownResetKey);
                        cooldownJustExpired = true;
                    } else {
                        // Still in cooldown period
                        Long currentCount = redisTemplate.opsForZSet().zCard(key);
                        log.debug("Still in cooldown for key: {}, currentCount: {}", key, currentCount);

                        if (currentCount != null && currentCount < config.maxRequests()) {
                            throw buildResendCooldownException(type.name(), config.cooldownSeconds(), cooldownReset);
                        } else {
                            throw buildRateLimitExceededException(
                                    type.name(), config.maxRequests(),
                                    currentCount != null ? currentCount.intValue() : 0,
                                    0, true, config.cooldownSeconds(), cooldownReset,
                                    now + config.timeWindowSeconds());
                        }
                    }
                }
            }

            // Clean old entries from sliding window
            Long removedCount = redisTemplate.opsForZSet().removeRangeByScore(key, 0, windowStart);
            log.debug("Cleaned {} old entries from key: {}", removedCount, key);

            // Get current count after cleanup
            Long currentCount = redisTemplate.opsForZSet().zCard(key);
            if (currentCount == null) currentCount = 0L;

            log.debug("Current count after cleanup for key: {}: {}", key, currentCount);

            // Handle the case where cooldown just expired
            if (cooldownJustExpired) {
                // If we still have max requests in the window after cleanup,
                // don't immediately set another cooldown
                if (currentCount >= config.maxRequests()) {
                    log.info("Cooldown just expired but window still full for key: {}, currentCount: {}",
                            key, currentCount);

                    // Find when the next slot will be available
                    Set<ZSetOperations.TypedTuple<String>> oldestEntries =
                            redisTemplate.opsForZSet().rangeWithScores(key, 0, 0);

                    long nextAvailableTime = now + 1; // Default to 1 second later
                    if (!oldestEntries.isEmpty()) {
                        Double oldestScore = oldestEntries.iterator().next().getScore();
                        if (oldestScore != null) {
                            nextAvailableTime = oldestScore.longValue() + config.timeWindowSeconds() + 1;
                        }
                    }

                    log.debug("Next available time for key: {}: {}", key, nextAvailableTime);

                    throw buildRateLimitExceededException(
                            type.name(), config.maxRequests(), currentCount.intValue(), 0,
                            false, 0, 0, nextAvailableTime);
                }
            } else {
                // Normal rate limit check
                if (currentCount >= config.maxRequests()) {
                    // Set cooldown and throw rate limit exception
                    long cooldownReset = now + config.cooldownSeconds();

                    log.info("Rate limit exceeded for key: {}, setting cooldown until: {}",
                            key, cooldownReset);

                    redisTemplate.opsForValue().set(lockKey, "1", Duration.ofSeconds(config.cooldownSeconds()));
                    redisTemplate.opsForValue().set(cooldownResetKey, String.valueOf(cooldownReset),
                            Duration.ofSeconds(config.cooldownSeconds()));

                    throw buildRateLimitExceededException(
                            type.name(), config.maxRequests(), currentCount.intValue(), 0,
                            true, config.cooldownSeconds(), cooldownReset,
                            now + config.timeWindowSeconds());
                }
            }

            // Add current request
            String requestMember = now + ":" + System.nanoTime();
            redisTemplate.opsForZSet().add(key, requestMember, now);
            redisTemplate.expire(key, Duration.ofSeconds(config.timeWindowSeconds() + config.cooldownSeconds() + 60));

            log.debug("Request allowed for key: {}, new count: {}", key, currentCount + 1);

        } catch (RateLimitExceededException | ResendCooldownException e) {
            throw e;
        } catch (Exception e) {
            log.error("Java fallback failed for key: {}", key, e);
            // Allow request to proceed on unexpected errors
        }
    }

    private String generateRateLimitKey(RateLimitType type, AuthenticationIdentifier request) {
        return switch (type) {
            case UNIQUE_IDENTIFIER -> {
                if (request.getUniqueIdentifier() == null || request.getUniqueIdentifier().trim().isEmpty()) {
                    log.warn("UniqueIdentifier is null or empty for rate limit key generation");
                    yield null;
                }
                yield RATE_LIMIT + RATE_LIMIT_MOBILE + request.getUniqueIdentifier();
            }
            case DEVICE_ID -> {
                if (request.getDeviceId() == null || request.getDeviceId().trim().isEmpty()) {
                    log.warn("DeviceId is null or empty for rate limit key generation");
                    yield null;
                }
                yield RATE_LIMIT + RATE_LIMIT_DEVICE + request.getDeviceId();
            }
            default -> {
                log.warn("Unknown rate limit type: {}", type);
                yield null;
            }
        };
    }

    private RateLimitExceededException buildRateLimitExceededException(
            String type, int maxRequests, int currentCount, int remaining,
            boolean inCooldown, long cooldownTime, long cooldownResetEpoch, long windowResetEpoch) {

        Instant cooldownReset = cooldownResetEpoch > 0 ? Instant.ofEpochSecond(cooldownResetEpoch) : null;
        Instant windowReset = Instant.ofEpochSecond(windowResetEpoch);

        RateLimitInfo rateLimitInfo = RateLimitInfo.exceeded(
                type, maxRequests, currentCount, remaining,
                inCooldown, cooldownTime, cooldownReset, windowReset);

        log.info("Rate limit exceeded - type: {}, maxRequests: {}, currentCount: {}, remaining: {}, inCooldown: {}, cooldownTime: {}, cooldownReset: {}, windowReset: {}",
                type, maxRequests, currentCount, remaining, inCooldown, cooldownTime, cooldownReset, windowReset);

        return new RateLimitExceededException(
                RateLimitExceededException.Messages.RATE_LIMIT_EXCEEDED,
                RateLimitExceededException.Codes.RATE_LIMIT_EXCEEDED,
                rateLimitInfo);
    }

    private ResendCooldownException buildResendCooldownException(
            String type, long cooldownSeconds, long cooldownResetEpoch) {

        Instant cooldownReset = Instant.ofEpochSecond(cooldownResetEpoch);

        log.info("Resend cooldown active - type: {}, cooldownSeconds: {}, cooldownReset: {}",
                type, cooldownSeconds, cooldownReset);

        return new ResendCooldownException(
                String.format("Please wait %d seconds before requesting a new OTP", cooldownSeconds),
                type,
                cooldownSeconds,
                cooldownReset);
    }

    // Inner record class to reduce method parameters
    private record RateLimitConfig(int maxRequests, int timeWindowSeconds, int cooldownSeconds) {
        @Override
        public String toString() {
            return String.format("RateLimitConfig{maxRequests=%d, timeWindowSeconds=%d, cooldownSeconds=%d}",
                    maxRequests, timeWindowSeconds, cooldownSeconds);
        }
    }
}
