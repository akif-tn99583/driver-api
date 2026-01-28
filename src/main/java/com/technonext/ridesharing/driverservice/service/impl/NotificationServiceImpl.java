package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.model.enums.Channel;
import com.technonext.ridesharing.driverservice.model.dto.event.*;
import com.technonext.ridesharing.driverservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    @Value("${kafka.topics.incoming}")
    String topic;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Sends OTP event to Kafka topic for further processing.
     *
     * @param mobile mobile number to which OTP will be sent
     * @param otp generated OTP
     */
    @Override
    @Async("taskExecutor")
    public void publishOtpToMobile(String mobile, String otp) {
        String key = mobile + "-" + System.currentTimeMillis();
        try {
            NotificationEvent event = buildOtpNotificationEvent(
                    Channel.SMS,
                    mobile,
                    otp,
                    "[PortYou Driver] Use OTP: " + otp + " to proceed with Login. This OTP will be valid for 2 minutes. Please do not share it with anyone."
            );

            log.info("Producing Mobile OTP NotificationEvent to topic [{}] with key [{}]", topic, key);

            kafkaTemplate.send(topic, key, event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Failed to produce Mobile OTP NotificationEvent for [{}]", mobile, ex);
                        } else {
                            log.info("Successfully produced Mobile OTP NotificationEvent for [{}] -> partition [{}], offset [{}]",
                                    mobile,
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception e) {
            log.error("Unexpected error while producing Mobile OTP NotificationEvent for [{}]", mobile, e);
        }
    }

    /**
     * Sends OTP event to Kafka topic for further processing.
     *
     * @param email to which OTP will be sent
     * @param otp generated OTP
     */
    @Override
    @Async("taskExecutor")
    public void publishOtpToEmail(String email, String otp) {
        String key = email + "-" + System.currentTimeMillis();
        try {
            NotificationEvent event = buildOtpNotificationEvent(
                    Channel.EMAIL,
                    email,
                    otp,
                    otp
            );

            log.info("Producing Email OTP NotificationEvent to topic [{}] with key [{}]", topic, key);

            kafkaTemplate.send(topic, key, event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Failed to produce Email OTP NotificationEvent for [{}]", email, ex);
                        } else {
                            log.info("Successfully produced Email OTP NotificationEvent for [{}] -> partition [{}], offset [{}]",
                                    email,
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception e) {
            log.error("Unexpected error while producing Email OTP NotificationEvent for [{}]", email, e);
        }
    }

    /**
     * Generic builder for OTP NotificationEvent
     */
    private NotificationEvent buildOtpNotificationEvent(Channel channel, String recipient, String otp, String body) {
        String eventId = "evt-" + System.currentTimeMillis();
        String traceId = "trace-" + channel.name().toLowerCase() + "-" + UUID.randomUUID();
        String userId = recipient;

        NotificationEvent.NotificationEventBuilder builder = NotificationEvent.builder()
                .eventId(eventId)
                .traceId(traceId)
                .userId(userId)
                .channels(Set.of(channel))
                .templateCode(channel == Channel.SMS ? "MOBILE_OTP" : "EMAIL_OTP")
                .locale("en_US")
                .data(Map.of("otp", otp))
                .scheduleAt(Instant.now())
                .attrs(Map.of("source", "AuthService"));

        if (channel == Channel.SMS) {
            builder.sms(SmsPayload.builder()
                    .to(recipient)
                    .body(body)
                    .unicode(false)
                    .senderId("RideShare")
                    .region("BD")
                    .build());
        } else if (channel == Channel.EMAIL) {
            builder.email(EmailPayload.builder()
                    .to(recipient)
                    .subject("OTP verification code")
                    .body(body)
                    .build());
        }

        return builder.build();
    }
}