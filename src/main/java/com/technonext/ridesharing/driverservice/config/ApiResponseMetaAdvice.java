package com.technonext.ridesharing.driverservice.config;

import com.technonext.ridesharing.driverservice.model.dto.response.ApiResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.base.MetaData;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@ControllerAdvice
@Component
public class ApiResponseMetaAdvice implements ResponseBodyAdvice<Object> {

    @Value("${spring.profiles.active:default}")
    private String environment;

    @Value("${app.api-version:1.0.0}")
    private String apiVersion;

    @Value("${app.region:local}")
    private String region;

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        // let it run; we'll guard on type in beforeBodyWrite
        return true;
    }

    @Override
    public Object beforeBodyWrite(
        Object body,
        MethodParameter returnType,
        MediaType selectedContentType,
        Class<? extends HttpMessageConverter<?>> selectedConverterType,
        ServerHttpRequest serverRequest,
        ServerHttpResponse serverResponse) {

        if (!(body instanceof ApiResponse<?> api)) {
            return body;
        }

        HttpServletRequest req = ((ServletServerHttpRequest) serverRequest).getServletRequest();

        // Prefer request attributes set by filter; fall back to ThreadContext
        String traceId   = firstNonBlank(
            (String) req.getAttribute("traceId"),
                ThreadContext.get("traceId")
        );
        String requestId = firstNonBlank(
            (String) req.getAttribute("requestId"),
                ThreadContext.get("requestId")
        );

        Long reqTimeMs = null;
        Object attr = req.getAttribute("reqDurationMs");
        if (attr instanceof Long l) reqTimeMs = l;

        MetaData meta = MetaData.builder()
            .timestamp(OffsetDateTime.now(ZoneOffset.UTC).toString())
            .traceId(traceId)
            .requestId(requestId)
            .apiVersion(apiVersion)
            .environment(environment)
            .region(region)
            .clientIp(extractClientIp(req))
            .requestTime(reqTimeMs)
            // If you pass correlation IDs via headers, add them here:
            .correlationId(firstNonBlank(
                req.getHeader("X-Correlation-Id"),
                    ThreadContext.get("correlationId")
            ))
            .build();

        api.setMeta(meta); // Lombok @Data gives you the setter
        return api;
    }

    private static String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) return a;
        if (b != null && !b.isBlank()) return b;
        return null;
    }

    private static String extractClientIp(HttpServletRequest request) {
        String h = request.getHeader("X-Forwarded-For");
        if (h != null && !h.isBlank()) {
            // take first IP
            int comma = h.indexOf(',');
            return comma > 0 ? h.substring(0, comma).trim() : h.trim();
        }
        h = request.getHeader("X-Real-IP");
        if (h != null && !h.isBlank()) return h.trim();
        return request.getRemoteAddr();
    }
}
