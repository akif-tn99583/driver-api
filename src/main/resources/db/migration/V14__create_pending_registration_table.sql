-- V14__create_pending_registrations_table.sql

CREATE TABLE pending_registrations (
                                       id BIGSERIAL PRIMARY KEY,
                                       pid VARCHAR(255) UNIQUE,
                                       social_id VARCHAR(255),
                                       social_auth_provider VARCHAR(30),
                                       email VARCHAR(100),
                                       email_login BOOLEAN NOT NULL DEFAULT FALSE,
                                       status VARCHAR(30) NOT NULL,

                                       created_by VARCHAR(255),
                                       created_at TIMESTAMP WITH TIME ZONE,
                                       updated_by VARCHAR(255),
                                       updated_at TIMESTAMP WITH TIME ZONE
);

-- Performance indexes
-- Ensure `pid` is unique if used as a public identifier
CREATE UNIQUE INDEX idx_pending_registrations_pid ON pending_registrations (pid);

-- Index to quickly find a record by social ID and provider
CREATE INDEX idx_pending_registrations_social ON pending_registrations (social_id, social_auth_provider);

-- Index for filtering or sorting by email login status
CREATE INDEX idx_pending_registrations_email_login ON pending_registrations (email_login);

-- Index for status-based queries
CREATE INDEX idx_pending_registrations_status ON pending_registrations (status);

-- Optional: indexes on audit columns if used for filtering/sorting
CREATE INDEX idx_pending_registrations_created_at ON pending_registrations (created_at);
CREATE INDEX idx_pending_registrations_updated_at ON pending_registrations (updated_at);