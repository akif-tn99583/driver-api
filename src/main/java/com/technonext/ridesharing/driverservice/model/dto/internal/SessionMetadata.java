package com.technonext.ridesharing.driverservice.model.dto.internal;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionMetadata {

    /**
     * Unique session ID
     */
    private String sessionId;

    /**
     * Device identifier from which the session was created
     */
    private String deviceId;

    /**
     * Token version associated with this session
     * Helps invalidate old tokens and manage silent login
     */
    private int tokenVersion;
}
