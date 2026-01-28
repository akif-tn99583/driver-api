package com.technonext.ridesharing.driverservice.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "grpc.client")
@Data
public class GrpcClientProperties {

    private ClientConfig fleetService;

    @Data
    public static class ClientConfig {
        private String host;
        private int port;
    }
}

