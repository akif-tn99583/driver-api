package com.technonext.ridesharing.driverservice.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@ConfigurationProperties(prefix = "otp")
@Data
public class OtpProperties {

    private SharedSecret sharedSecret;
    private Time time;
    private Hashing hashing;
    private int otpDigit;

    @Data
    public static class SharedSecret {
        private String identifier;
        private String device;
    }

    @Data
    public static class Time {
        private int step;
        private int otpExpiration;
        private int maxIncorrectOtpAttempt;
        private int incorrectOtpAttemptWindowMinutes;
        private int incorrectOtpCooldownMinutes;

        public Duration getAttemptWindowDuration() {
            return Duration.ofMinutes(incorrectOtpAttemptWindowMinutes);
        }

        public Duration getCooldownDuration() {
            return Duration.ofMinutes(incorrectOtpCooldownMinutes);
        }

        public Duration getOtpExpirationDuration() {
            return Duration.ofSeconds(otpExpiration);
        }
    }

    @Data
    public static class Hashing {
        private String secret;
        private String identifier;
        private String device;
    }
}
