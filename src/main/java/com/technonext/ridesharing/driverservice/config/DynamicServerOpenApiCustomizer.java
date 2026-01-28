package com.technonext.ridesharing.driverservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.servers.Server;
import lombok.extern.log4j.Log4j2;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@Component
@Log4j2
public class DynamicServerOpenApiCustomizer implements OpenApiCustomizer {

    @Override
    public void customise(OpenAPI openApi) {
        try {
            // Get the current request's base URL
            String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();

            log.info("OpenAPI Customizer - Detected base URL: {}", baseUrl);

            Server server = new Server();
            server.setUrl(baseUrl);
            server.setDescription("Current Server (" + baseUrl + ")");

            openApi.setServers(List.of(server));

            log.info("OpenAPI Customizer - Set server URL to: {}", baseUrl);

        } catch (Exception e) {
            log.error("OpenAPI Customizer - Error detecting base URL, using fallback", e);

            // Fallback
            Server fallbackServer = new Server();
            fallbackServer.setUrl("http://localhost:8082");
            fallbackServer.setDescription("Fallback Server");

            openApi.setServers(List.of(fallbackServer));
        }
    }
}