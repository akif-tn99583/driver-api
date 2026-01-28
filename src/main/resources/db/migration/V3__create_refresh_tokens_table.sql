-- V3__create_refresh_tokens_table.sql

-- ===========================================
-- Table: refresh_tokens
-- ===========================================
CREATE TABLE refresh_tokens (
         id BIGSERIAL PRIMARY KEY,                      -- Auto-increment unique ID for each token record

         token TEXT NOT NULL UNIQUE,                    -- Unique refresh token string (e.g., JWT or UUID)

         driver_id VARCHAR(20) NOT NULL,                -- Driver owning this token (FK to drivers.id)

         device_id VARCHAR(30) NOT NULL,                -- Device identifier associated with the token

         expiry_date TIMESTAMP WITH TIME ZONE NOT NULL, -- Expiration datetime of the token

         active BOOLEAN NOT NULL DEFAULT TRUE,          -- Flag indicating if token is active or revoked

         -- Auditing
         created_by VARCHAR(50),                         -- Creator (user/system) of this record
         created_at TIMESTAMP WITH TIME ZONE NOT NULL,   -- Creation timestamp
         updated_by VARCHAR(50),                         -- Last updater (user/system)
         updated_at TIMESTAMP WITH TIME ZONE,            -- Last update timestamp

         CONSTRAINT uk_driver_device UNIQUE (driver_id, device_id)  -- One token per driver-device pair
);

-- Indexes for performance
CREATE INDEX idx_token ON refresh_tokens(token);                        -- Fast lookup by token
CREATE INDEX idx_driver_device ON refresh_tokens(driver_id, device_id); -- Fast lookup by driver and device