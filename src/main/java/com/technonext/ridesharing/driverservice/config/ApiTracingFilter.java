package com.technonext.ridesharing.driverservice.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@Log4j2
@RequiredArgsConstructor
public class ApiTracingFilter extends OncePerRequestFilter {

    private static final String TRACE_ID = "traceId";
    private static final String SPAN_ID = "spanId";
    private static final String REQUEST_ID = "requestId";
    private static final String CLIENT_IP = "clientIp";
    private static final String USER_AGENT = "userAgent";

    private static final Set<String> EXCLUDED_PATHS = Set.of(
            "/swagger-ui", "/v3/api-docs", "/actuator", "/favicon.ico",
            "/webjars", "/static", "/css", "/js", "/images"
    );

    private static final Set<String> RESPONSE_FIELDS_TO_HIDE = Set.of("data");

    private static final Set<String> SENSITIVE_FIELDS = Set.of(
            "password", "token", "secret", "key", "authorization", "credential",
            "otp", "pin", "ssn", "credit_card", "cvv", "access_token",
            "refresh_token", "id_token", "client_secret", "api_key"
    );

    private final ObjectMapper objectMapper;
    private final Tracer tracer;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return EXCLUDED_PATHS.stream().anyMatch(path::startsWith);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        var requestWrapper = new ContentCachingRequestWrapper(request);
        var responseWrapper = new ContentCachingResponseWrapper(response);

        // Tracing info
        var span = tracer.currentSpan();
        String traceId = span != null ? span.context().traceId() : null;
        String spanId  = span != null ? span.context().spanId()  : null;
        String requestId = generateShortId();

        // Client info
        String clientIp = extractClientIp(request);
        String userAgent = request.getHeader("User-Agent");

        // Set MDC / ThreadContext
        if (traceId != null) ThreadContext.put(TRACE_ID, traceId);
        if (spanId != null) ThreadContext.put(SPAN_ID, spanId);
        ThreadContext.put(REQUEST_ID, requestId);
        ThreadContext.put(CLIENT_IP, clientIp);
        ThreadContext.put(USER_AGENT, userAgent);

        // Make info available downstream
        request.setAttribute(TRACE_ID, traceId);
        request.setAttribute(SPAN_ID, spanId);
        request.setAttribute(REQUEST_ID, requestId);
        request.setAttribute(CLIENT_IP, clientIp);
        request.setAttribute(USER_AGENT, userAgent);

        // Response headers
        if (traceId != null) {
            responseWrapper.setHeader("X-Trace-Id", traceId);
            responseWrapper.setHeader("traceparent", String.format("00-%s-%s-01", traceId, spanId));
        }
        responseWrapper.setHeader("X-Request-Id", requestId);

        long startNs = System.nanoTime();
        try {
            logApiStart(requestWrapper, traceId, spanId, clientIp, userAgent);
            chain.doFilter(requestWrapper, responseWrapper);
            long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs);
            request.setAttribute("reqDurationMs", durationMs);
            logApiEnd(requestWrapper, responseWrapper, traceId, spanId, durationMs, clientIp, userAgent);
        } finally {
            ThreadContext.clearAll();
            responseWrapper.copyBodyToResponse();
        }
    }

    private void logApiStart(ContentCachingRequestWrapper request, String traceId, String spanId,
                             String clientIp, String userAgent) {
        String params = getQueryParams(request);
        log.info("🚀 {} {}{} | trace={} span={} req={} | ip={} | ua={}",
                request.getMethod(),
                request.getRequestURI(),
                params,
                traceId,
                spanId,
                ThreadContext.get(REQUEST_ID),
                clientIp,
                userAgent
        );
    }

    private void logApiEnd(ContentCachingRequestWrapper request, ContentCachingResponseWrapper response,
                           String traceId, String spanId, long duration, String clientIp, String userAgent) {

        String requestBody = getRequestBody(request);
        String responseBody = getFilteredResponseBody(response);
        boolean ok = response.getStatus() < 400;
        String icon = ok ? "✅" : "❌";

        if (ok) {
            log.info("{} {} {} | trace={} span={} req={} | {}ms | ip={} | ua={} | req={} | res={}",
                    icon, request.getMethod(), request.getRequestURI(),
                    traceId, spanId, ThreadContext.get(REQUEST_ID),
                    duration, clientIp, userAgent,
                    requestBody.isEmpty() ? "[EMPTY]" : requestBody,
                    responseBody.isEmpty() ? "[EMPTY]" : responseBody
            );
        } else {
            log.warn("{} {} {} | trace={} span={} req={} | {}ms | status={} | ip={} | ua={} | req={} | res={}",
                    icon, request.getMethod(), request.getRequestURI(),
                    traceId, spanId, ThreadContext.get(REQUEST_ID),
                    duration, response.getStatus(), clientIp, userAgent,
                    requestBody.isEmpty() ? "[EMPTY]" : requestBody,
                    responseBody
            );
        }
    }

    private String extractClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddr();
        } else {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    // --- Existing methods for masking / request/response parsing ---
    private String getQueryParams(HttpServletRequest request) {
        String q = request.getQueryString();
        if (q == null || q.isEmpty()) return "";
        String masked = q
                .replaceAll("(?i)(password|token|secret|key|otp|pin)=[^&]*", "$1=[HIDDEN]")
                .replaceAll("(?i)(phone|mobile)=([+]?\\d{7,})", "$1=****$2");
        return "?" + masked;
    }

    private String getRequestBody(ContentCachingRequestWrapper request) {
        String contentType = request.getContentType();
        if (contentType != null && (contentType.contains("multipart")
                || contentType.contains("octet-stream")
                || contentType.contains("image/")
                || contentType.contains("video/")
                || contentType.contains("audio/"))) {
            return "[BINARY-CONTENT]";
        }
        byte[] buf = request.getContentAsByteArray();
        if (buf.length == 0) return "";
        String body = new String(buf, StandardCharsets.UTF_8);
        try {
            JsonNode n = objectMapper.readTree(body);
            return objectMapper.writeValueAsString(maskSensitiveFields(n));
        } catch (Exception e) {
            return maskNonJsonContent(body);
        }
    }

    private String getFilteredResponseBody(ContentCachingResponseWrapper response) {
        String contentType = response.getContentType();
        if (contentType != null && (contentType.contains("image/")
                || contentType.contains("video/")
                || contentType.contains("audio/")
                || contentType.contains("application/pdf")
                || contentType.contains("application/zip"))) {
            return "[BINARY-RESPONSE]";
        }
        byte[] buf = response.getContentAsByteArray();
        if (buf.length == 0) return "";
        String body = new String(buf, StandardCharsets.UTF_8);
        try {
            JsonNode n = objectMapper.readTree(body);
            return objectMapper.writeValueAsString(maskSensitiveFields(n));
        } catch (Exception e) {
            return truncate(body, 300);
        }
    }

    private JsonNode maskSensitiveFields(JsonNode node) {
        if (node.isObject()) {
            var obj = objectMapper.createObjectNode();
            node.fieldNames().forEachRemaining(name -> {
                if (isSensitiveField(name)) {
                    obj.put(name, maskFieldValue(name, node.get(name).asText()));
                } else {
                    obj.set(name, maskSensitiveFields(node.get(name)));
                }
            });
            return obj;
        } else if (node.isArray()) {
            var arr = objectMapper.createArrayNode();
            node.elements().forEachRemaining(e -> arr.add(maskSensitiveFields(e)));
            return arr;
        }
        return node;
    }

    private boolean isSensitiveField(String fieldName) {
        String f = fieldName.toLowerCase();
        if (SENSITIVE_FIELDS.contains(f)) return true;
        if (RESPONSE_FIELDS_TO_HIDE.contains(f)) return true;
        return SENSITIVE_FIELDS.stream().anyMatch(f::contains)
                || f.contains("phone") || f.contains("mobile")
                || f.contains("email") || f.contains("card")
                || f.contains("device");
    }

    private String maskFieldValue(String fieldName, String value) {
        if (value == null || value.isEmpty()) return value;
        String f = fieldName.toLowerCase();
        if (f.contains("password") || f.contains("token") || f.contains("secret")
                || f.contains("key") || f.contains("otp") || f.contains("pin")) {
            return "[HIDDEN]";
        }
        if (f.contains("phone") || f.contains("mobile")) return maskIdentifier(value, 4);
        if (f.contains("email")) return maskEmail(value);
        if (f.contains("card") || f.contains("account")) return maskIdentifier(value, 4);
        if (f.contains("device")) return maskIdentifier(value, 6);
        return "[MASKED]";
    }

    private String maskIdentifier(String v, int showLast) {
        if (v.length() <= showLast) return "[MASKED]";
        return "****" + v.substring(v.length() - showLast);
    }

    private String maskEmail(String email) {
        if (!email.contains("@")) return "[MASKED]";
        String[] parts = email.split("@");
        String user = parts[0], domain = parts[1];
        if (user.length() <= 2) return "[MASKED]@" + domain;
        return user.substring(0, 2) + "****@" + domain;
    }

    private String maskNonJsonContent(String s) {
        return s.replaceAll("(?i)(password|token|secret|key|otp|pin)=\\S+", "$1=[HIDDEN]")
                .replaceAll("(?i)(phone|mobile)=([+]?\\d{7,})", "$1=****$2")
                .replaceAll("(?i)(email)=([^@\\s]+@[^&\\s]+)", "$1=[MASKED]");
    }

    private String generateShortId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private String truncate(String s, int max) {
        if (s == null || s.length() <= max) return s != null ? s : "";
        return s.substring(0, max - 3) + "...";
    }
}
