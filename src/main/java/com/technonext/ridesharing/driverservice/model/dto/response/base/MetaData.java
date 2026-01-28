package com.technonext.ridesharing.driverservice.model.dto.response.base;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MetaData {
    private String timestamp;
    private String traceId;
    private String apiVersion;
    private String requestId;
    private String environment;
    private String region;
    private String clientIp;
    private Long requestTime;
    private String correlationId;
    private RateLimitInfo rateLimitInfo;
}
