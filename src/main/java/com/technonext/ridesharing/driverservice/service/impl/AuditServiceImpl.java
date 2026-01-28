package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.model.entity.scylla.TokenAudit;
import com.technonext.ridesharing.driverservice.model.enums.AuditEventType;
import com.technonext.ridesharing.driverservice.model.enums.TokenType;
import com.technonext.ridesharing.driverservice.repository.scylla.TokenAuditRepository;
import com.technonext.ridesharing.driverservice.security.jwt.JwtTokenProvider;
import com.technonext.ridesharing.driverservice.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Log4j2
public class AuditServiceImpl implements AuditService {

    private final TokenAuditRepository tokenAuditRepository;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Async
    public void auditTokenAsync(String token, AuditEventType action, TokenType tokenType, String ipAddress, String userAgent) {
        try {
            String jwtId = jwtTokenProvider.getJwtIdFromToken(token);
            String sessionId = jwtTokenProvider.getSessionIdFromToken(token);
            String driverId = jwtTokenProvider.getSubjectIdFromToken(token);
            Date expiresAt = jwtTokenProvider.getExpirationFromToken(token);

            if (jwtId == null || sessionId == null || driverId == null || expiresAt == null) {
                log.warn("Skipping audit: Missing required claims in token");
                return;
            }

            TokenAudit audit = TokenAudit.builder()
                    .jwtId(jwtId)
                    .driverId(driverId)
                    .sessionId(UUID.fromString(sessionId))
                    .tokenType(tokenType.name())
                    .action(action.name())
                    .eventTime(Instant.now())
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .expiresAt(expiresAt.toInstant())
                    .build();

            tokenAuditRepository.save(audit);
            log.debug("Driver token audit saved successfully for driver: {}", driverId);

        } catch (Exception e) {
            log.warn("Failed to audit driver token: {}", e.getMessage(), e);
        }
    }
}
