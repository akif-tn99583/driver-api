package com.technonext.ridesharing.driverservice.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "driver-registration")
@Data
public class DriverRegistrationProperties {
    public int stepSize;
}
