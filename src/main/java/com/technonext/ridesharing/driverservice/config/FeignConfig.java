package com.technonext.ridesharing.driverservice.config;

import com.technonext.ridesharing.driverservice.client.FeignInterceptor;
import com.technonext.ridesharing.driverservice.security.util.SecurityUtils;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import feign.codec.ErrorDecoder;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.propagation.Propagator;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.util.StringUtils;

@Configuration
public class FeignConfig {

    /* -------- Interceptors -------- */

    /**
     * Inject OpenTelemetry/Micrometer tracing headers into every Feign request.
     * This carries the current trace/span to the next service.
     */
    @Bean
    @Order(0)
    public RequestInterceptor otelPropagationInterceptor(Tracer tracer, Propagator propagator) {
        return (RequestTemplate template) -> {
            Span current = tracer.currentSpan();
            if (current != null) {
                propagator.inject(current.context(), template, (req, key, value) -> req.header(key, value));
            }
        };
    }

    /**
     * Forward app-level correlation headers for easy log/response correlation.
     * We send X-Request-Id (from your filter), and optionally X-Correlation-Id and X-Trace-Id.
     */
    @Bean
    @Order(1)
    public RequestInterceptor correlationHeadersInterceptor() {
        return (RequestTemplate template) -> {
            String requestId = ThreadContext.get("requestId");
            if (StringUtils.hasText(requestId)) {
                template.header("X-Request-Id", requestId);
            }
            String correlationId = ThreadContext.get("correlationId");
            if (StringUtils.hasText(correlationId)) {
                template.header("X-Correlation-Id", correlationId);
            }
            String traceId = ThreadContext.get("traceId");
            if (StringUtils.hasText(traceId)) {
                template.header("X-Trace-Id", traceId);
            }
        };
    }

    /**
     * Your existing JWT auth header injector.
     * Keep it last so it can set/override Authorization cleanly.
     */
    @Bean
    @Order(2)
    public RequestInterceptor jwtFeignInterceptor(SecurityUtils securityUtils) {
        return new FeignInterceptor(securityUtils);
    }

    /* -------- Error decoding -------- */

    @Bean
    public ErrorDecoder errorDecoder() {
        return new CustomErrorDecoder();
    }

    public static class CustomErrorDecoder implements ErrorDecoder {
        private final ErrorDecoder defaultErrorDecoder = new Default();

        @Override
        public Exception decode(String methodKey, feign.Response response) {
            return switch (response.status()) {
                case 400 -> new RuntimeException("Bad Request: " + methodKey);
                case 404 -> new RuntimeException("Not Found: " + methodKey);
                case 500 -> new RuntimeException("Internal Server Error: " + methodKey);
                default -> defaultErrorDecoder.decode(methodKey, response);
            };
        }
    }
}
