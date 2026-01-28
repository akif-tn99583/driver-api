package com.technonext.ridesharing.driverservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.AnnotationIntrospectorPair;
import com.fasterxml.jackson.databind.introspect.JacksonAnnotationIntrospector;
import com.technonext.ridesharing.driverservice.annotation.JsonDevOnly;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

@Configuration
public class JacksonConfig {

    @Bean
    @Primary
    public ObjectMapper objectMapper(Environment environment) {
        ObjectMapper objectMapper = Jackson2ObjectMapperBuilder.json()
            .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .build();

        // Create the custom introspector for @JsonDevOnly
        DevOnlyAnnotationIntrospector customIntrospector = new DevOnlyAnnotationIntrospector(environment);

        // Combine with the default Jackson introspector
        AnnotationIntrospectorPair introspectorPair = new AnnotationIntrospectorPair(
            customIntrospector,
            new JacksonAnnotationIntrospector()
        );

        objectMapper.setAnnotationIntrospector(introspectorPair);
        return objectMapper;
    }

    public static class DevOnlyAnnotationIntrospector extends JacksonAnnotationIntrospector {
        private final Environment environment;

        public DevOnlyAnnotationIntrospector(Environment environment) {
            this.environment = environment;
        }

        @Override
        public boolean hasIgnoreMarker(AnnotatedMember m) {
            JsonDevOnly ann = _findAnnotation(m, JsonDevOnly.class);
            if (ann != null) {
                // Return true to ignore the field if NOT in dev or default profile
                return !isDevOrDefaultProfile();
            }
            return super.hasIgnoreMarker(m);
        }

        private boolean isDevOrDefaultProfile() {
            String[] activeProfiles = environment.getActiveProfiles();
            if (activeProfiles.length == 0) {
                return true; // Default profile - show the field
            }

            for (String profile : activeProfiles) {
                if ("dev".equals(profile) || "default".equals(profile)) {
                    return true;
                }
            }
            return false; // staging, prod, etc. - hide the field
        }
    }
}
