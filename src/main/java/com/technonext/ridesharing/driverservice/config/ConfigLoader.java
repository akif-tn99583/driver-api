package com.technonext.ridesharing.driverservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import lombok.Getter;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Log4j2
@Component
@Getter
public class ConfigLoader {

    private final ConfigConstants config;

    public ConfigLoader() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        // Enable automatic snake_case to camelCase mapping
        mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);

        InputStream is = getClass().getResourceAsStream("/app-config.json");
        if (is == null) {
            throw new IllegalStateException("Configuration file 'app-config.json' not found in classpath.");
        }

        this.config = mapper.readValue(is, ConfigConstants.class);
        log.info("Loaded config version: {}", config.getVersion());
    }
}
