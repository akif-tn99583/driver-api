package com.technonext.ridesharing.driverservice.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "referral")
public class ReferralProperties {
    
    private Sms sms = new Sms();
    private App app = new App();
    
    @Data
    public static class Sms {
        private String template;
    }
    
    @Data
    public static class App {
        private String downloadUrl;
    }
}
