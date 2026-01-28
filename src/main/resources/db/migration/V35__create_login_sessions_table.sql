-- V35__create_login_sessions_table.sql

CREATE TABLE login_sessions (
                                session_id UUID PRIMARY KEY,
                                driver_id VARCHAR(20) NOT NULL,
                                device_id VARCHAR(25),
                                ip_address VARCHAR(45),
                                user_agent TEXT,
                                last_access_at TIMESTAMPTZ,
                                revoked_at TIMESTAMPTZ,
                                revoked BOOLEAN DEFAULT FALSE,
                                reason VARCHAR(100),  -- USER_LOGOUT, LOGIN_FROM_ANOTHER_DEVICE, SESSION_EXPIRED, TOKEN_COMPROMISED
                                token_version INT NOT NULL DEFAULT 1,
    -- Audit fields
                                created_by VARCHAR(50),
                                created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                                updated_by VARCHAR(50),
                                updated_at TIMESTAMPTZ DEFAULT now()
);

-- Enforce one active session per driver
CREATE UNIQUE INDEX ux_login_session_active_per_driver
    ON login_sessions (driver_id)
    WHERE revoked = FALSE;
