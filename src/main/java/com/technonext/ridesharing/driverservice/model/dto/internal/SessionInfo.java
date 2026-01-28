package com.technonext.ridesharing.driverservice.model.dto.internal;

import lombok.Builder;

/**
 * Immutable DTO representing authenticated user's session data,
 * extracted from JWT / SecurityContext.
 */
@Builder
public record SessionInfo(
        String subjectId,
        String sessionId,
        String deviceId,
        String jwtId,
        Integer tokenVersion
) {}
