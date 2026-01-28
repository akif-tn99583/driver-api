-- V4__create_driver_identities_tables.sql

-- ============================================
-- Table: driver_identities
-- Stores driver's identity document information
-- ============================================
CREATE TABLE driver_identities (
        id BIGSERIAL PRIMARY KEY,                                  -- Internal unique ID

        pid VARCHAR(20) UNIQUE NOT NULL,                        -- TSID (Time-Sorted Unique Identifier)

        driver_id VARCHAR(20) NOT NULL,                            -- Driver (can have multiple identities)

        identity_number VARCHAR(50) NOT NULL,                      -- Government-issued ID number
        identity_type VARCHAR(20) NOT NULL,                        -- Document type (e.g., NID, PASSPORT)

        identity_front_path VARCHAR(255),                          -- Path/URL to front of document
        identity_back_path VARCHAR(255),                           -- Path/URL to back of document

        issue_date DATE,                                           -- Date of issuance
        expiry_date DATE,                                          -- Date of expiration
        issuing_authority VARCHAR(100),                            -- Issuing agency name

        verification_status VARCHAR(20) DEFAULT 'PENDING',         -- PENDING, VERIFIED, REJECTED
        verification_notes TEXT,                                   -- Comments or reasons

        verified_by VARCHAR(50),                                   -- Admin/system who verified
        verified_at TIMESTAMP WITH TIME ZONE,                      -- Timestamp of verification

        -- Assignment and expiry tracking
        assignee VARCHAR(50),                                      -- Who is assigned to verify
        expire_at TIMESTAMP,                                       -- Assignment expiry

        -- Version control
        version INTEGER NOT NULL DEFAULT 1,                       -- Version number

        -- Auditing fields
        created_by VARCHAR(50),                                    -- Who created the record
        created_at TIMESTAMP WITH TIME ZONE NOT NULL,              -- When the record was created
        updated_by VARCHAR(50),                                    -- Who last updated
        updated_at TIMESTAMP WITH TIME ZONE                        -- When it was last updated
);

-- Indexes for performance
CREATE INDEX idx_driver_identity_driver_id
    ON driver_identities(driver_id);                          -- Lookup by driver

CREATE INDEX idx_driver_identity_verification_status
    ON driver_identities(verification_status);                -- Filter by status (PENDING, etc.)


-- ============================================
-- Table: driver_identity_verifications
-- History table for identity verification changes
-- ============================================
CREATE TABLE driver_identity_verifications (
        id BIGSERIAL PRIMARY KEY,                                  -- Internal audit log ID

        identity_id VARCHAR(20) NOT NULL,                          -- FK to driver_identities.identity_id

        verification_status VARCHAR(20) NOT NULL,                  -- Status at time of verification
        verification_notes TEXT,                                   -- Reason or explanation
        verified_by VARCHAR(50),                                   -- Who verified it
        verified_at TIMESTAMP WITH TIME ZONE NOT NULL,             -- When verification occurred

        -- Auditing fields
        created_by VARCHAR(50),                                    -- Creator of the log entry
        created_at TIMESTAMP WITH TIME ZONE NOT NULL               -- Timestamp of creation
);

-- Indexes for performance
CREATE INDEX idx_driver_identity_verifications_identity_id
    ON driver_identity_verifications(identity_id);             -- Query all logs for a given identity