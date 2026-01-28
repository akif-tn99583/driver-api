package com.technonext.ridesharing.driverservice.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Data
@Component
@ConfigurationProperties(prefix = "app")
@Validated
public class ApplicationProperties {

    private Verification verification = new Verification();

    @Data
    public static class Verification {

        private Questionnaire questionnaire = new Questionnaire();

        @Data
        public static class Questionnaire {
            private boolean enabled = false;
        }
    }
}
