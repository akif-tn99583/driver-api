package com.technonext.ridesharing.driverservice.security.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "jwt")
@Data
public class TokenProperties {
    private String secretKey;
    private long accessTokenExpiration;
    private long refreshTokenExpiration;
    private long sessionExpiration;
}
