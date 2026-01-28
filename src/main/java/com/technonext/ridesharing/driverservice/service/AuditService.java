package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.model.enums.AuditEventType;
import com.technonext.ridesharing.driverservice.model.enums.TokenType;

public interface AuditService {
    void auditTokenAsync(String token, AuditEventType action, TokenType tokenType, String ipAddress, String userAgent);
}

