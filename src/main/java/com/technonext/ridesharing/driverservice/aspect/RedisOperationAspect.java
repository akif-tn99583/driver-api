package com.technonext.ridesharing.driverservice.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.logging.log4j.ThreadContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collection;
import java.util.stream.Collectors;

@Aspect
@Component
@Log4j2
@RequiredArgsConstructor
public class RedisOperationAspect {

    private final ObjectMapper objectMapper;

    @Value("${spring.application.name:unknown-service}")
    private String serviceName;

    private static final String REDIS_LOG_PREFIX = "[REDIS]";

    // ==================== POINTCUTS ====================

    @Pointcut("execution(* org.springframework.data.redis.core.RedisTemplate.delete(..))")
    public void redisDelete() {}

    @Pointcut("execution(* org.springframework.data.redis.core.StringRedisTemplate.delete(..))")
    public void stringRedisDelete() {}

    @Pointcut("execution(* org.springframework.data.redis.core.RedisTemplate.expire(..))")
    public void redisExpire() {}

    @Pointcut("execution(* org.springframework.data.redis.core.RedisTemplate.hasKey(..))")
    public void redisHasKey() {}

    @Pointcut("execution(* org.springframework.data.redis.core.*.put*(..)) || " +
            "execution(* org.springframework.data.redis.core.*.set*(..)) || " +
            "execution(* org.springframework.data.redis.core.*.add(..))")
    public void redisWrite() {}

    @Pointcut("execution(* org.springframework.data.redis.core.*.get*(..)) || " +
            "execution(* org.springframework.data.redis.core.*.entries(..))")
    public void redisRead() {}

    @Pointcut("execution(* org.springframework.data.redis.core.*.increment*(..)) || " +
            "execution(* org.springframework.data.redis.core.*.decrement*(..))")
    public void redisIncDec() {}

    // ==================== AROUND ADVICES ====================

    @Around("redisDelete() || stringRedisDelete()")
    public Object trackDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        return trackOperation(joinPoint, "DELETE", true);
    }

    @Around("redisExpire()")
    public Object trackExpire(ProceedingJoinPoint joinPoint) throws Throwable {
        return trackOperation(joinPoint, "EXPIRE", true);
    }

    @Around("redisWrite()")
    public Object trackWrite(ProceedingJoinPoint joinPoint) throws Throwable {
        return trackOperation(joinPoint, "WRITE", true);
    }

    @Around("redisRead()")
    public Object trackRead(ProceedingJoinPoint joinPoint) throws Throwable {
        // Only log reads for session keys to reduce noise
        return trackOperation(joinPoint, "READ", false);
    }

    @Around("redisHasKey()")
    public Object trackHasKey(ProceedingJoinPoint joinPoint) throws Throwable {
        return trackOperation(joinPoint, "HAS_KEY", false);
    }

    @Around("redisIncDec()")
    public Object trackIncDec(ProceedingJoinPoint joinPoint) throws Throwable {
        return trackOperation(joinPoint, "INC/DEC", true);
    }

    // ==================== CORE TRACKING METHOD ====================

    private Object trackOperation(ProceedingJoinPoint joinPoint,
                                  String operationType,
                                  boolean alwaysLog) throws Throwable {

        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        // Extract Redis keys
        String keys = extractKeys(args);

        // Only log if critical operation OR involves session/important keys
        boolean shouldLog = alwaysLog || isImportantKey(keys);

        // Get context from ThreadContext (populated by your ApiTracingFilter)
        String traceId = ThreadContext.get("traceId");
        String spanId = ThreadContext.get("spanId");
        String requestId = ThreadContext.get("requestId");
        String clientIp = ThreadContext.get("clientIp");

        if (shouldLog) {
            logBefore(operationType, methodName, keys, traceId, spanId, requestId, clientIp);
        }

        Object result = null;
        Throwable exception = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable t) {
            exception = t;
            throw t;
        } finally {
            long duration = System.currentTimeMillis() - startTime;

            if (shouldLog) {
                logAfter(operationType, methodName, keys, result, exception,
                        duration, traceId, spanId, requestId, clientIp);
            }
        }
    }

    // ==================== LOGGING METHODS ====================

    private void logBefore(String operation, String method, String keys,
                           String traceId, String spanId, String requestId, String clientIp) {

        String caller = getCallerInfo();
        String threadName = Thread.currentThread().getName();

        log.warn("{} [START] operation={} | method={} | keys={} | caller={} | trace={} | span={} | req={} | ip={} | thread={} | service={} | timestamp={}",
                REDIS_LOG_PREFIX,
                operation,
                method,
                keys,
                caller,
                traceId != null ? traceId : "N/A",
                spanId != null ? spanId : "N/A",
                requestId != null ? requestId : "N/A",
                clientIp != null ? clientIp : "N/A",
                threadName,
                serviceName,
                Instant.now()
        );
    }

    private void logAfter(String operation, String method, String keys, Object result,
                          Throwable exception, long duration,
                          String traceId, String spanId, String requestId, String clientIp) {

        String caller = getCallerInfo();
        String resultInfo = formatResult(result, exception);
        String status = exception != null ? "FAILED" : "SUCCESS";
        String threadName = Thread.currentThread().getName();

        if (exception != null) {
            log.error("{} [END] operation={} | method={} | keys={} | status={} | result={} | duration={}ms | caller={} | trace={} | span={} | req={} | ip={} | thread={} | service={} | error={}",
                    REDIS_LOG_PREFIX,
                    operation,
                    method,
                    keys,
                    status,
                    resultInfo,
                    duration,
                    caller,
                    traceId != null ? traceId : "N/A",
                    spanId != null ? spanId : "N/A",
                    requestId != null ? requestId : "N/A",
                    clientIp != null ? clientIp : "N/A",
                    threadName,
                    serviceName,
                    exception.getMessage()
            );
        } else {
            log.warn("{} [END] operation={} | method={} | keys={} | status={} | result={} | duration={}ms | caller={} | trace={} | span={} | req={} | ip={} | thread={} | service={}",
                    REDIS_LOG_PREFIX,
                    operation,
                    method,
                    keys,
                    status,
                    resultInfo,
                    duration,
                    caller,
                    traceId != null ? traceId : "N/A",
                    spanId != null ? spanId : "N/A",
                    requestId != null ? requestId : "N/A",
                    clientIp != null ? clientIp : "N/A",
                    threadName,
                    serviceName
            );
        }
    }

    // ==================== HELPER METHODS ====================

    private String extractKeys(Object[] args) {
        if (args == null || args.length == 0) {
            return "NO_KEYS";
        }

        StringBuilder keys = new StringBuilder();

        for (Object arg : args) {
            if (arg instanceof String) {
                keys.append((String) arg).append(", ");
            } else if (arg instanceof Collection) {
                Collection<?> collection = (Collection<?>) arg;
                String collectionKeys = collection.stream()
                        .map(Object::toString)
                        .collect(Collectors.joining(", "));
                keys.append("[").append(collectionKeys).append("], ");
            }
        }

        String result = keys.toString();
        return result.isEmpty() ? "NO_KEYS" : result.substring(0, Math.max(0, result.length() - 2));
    }

    private boolean isImportantKey(String keys) {
        if (keys == null) return false;
        String lowerKeys = keys.toLowerCase();
        return lowerKeys.contains("session")
                || lowerKeys.contains("user:")
                || lowerKeys.contains("token")
                || lowerKeys.contains("blacklist");
    }

    private String formatResult(Object result, Throwable exception) {
        if (exception != null) {
            return "FAILED";
        }

        if (result == null) {
            return "NULL";
        }

        if (result instanceof Boolean) {
            return ((Boolean) result) ? "TRUE" : "FALSE";
        }

        if (result instanceof Number) {
            return result + " affected";
        }

        if (result instanceof Collection) {
            return ((Collection<?>) result).size() + " items";
        }

        return "SUCCESS";
    }

    private String getCallerInfo() {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();

        // Find first non-framework caller
        for (StackTraceElement element : stackTrace) {
            String className = element.getClassName();

            if (!className.startsWith("org.springframework") &&
                    !className.startsWith("org.aspectj") &&
                    !className.startsWith("java.lang") &&
                    !className.startsWith("jdk.internal") &&
                    !className.contains("$$EnhancerBySpringCGLIB") &&
                    !className.contains("RedisOperationAspect")) {

                return String.format("%s.%s():%d",
                        getSimpleClassName(className),
                        element.getMethodName(),
                        element.getLineNumber());
            }
        }

        return "UNKNOWN_CALLER";
    }

    private String getSimpleClassName(String fullClassName) {
        int lastDot = fullClassName.lastIndexOf('.');
        return lastDot > 0 ? fullClassName.substring(lastDot + 1) : fullClassName;
    }
}