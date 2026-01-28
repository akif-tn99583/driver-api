-- V6__create_driver_additional_identities_tables.sql

-- ===========================================================
-- Table: driver_additional_identities
-- Stores additional identity documents of people related to a driver
-- ===========================================================
CREATE TABLE driver_additional_identities (
        id BIGSERIAL PRIMARY KEY,                          -- Internal auto-incremented ID
        pid VARCHAR(20) UNIQUE NOT NULL,                   -- TSID (Time-Sorted Unique Identifier)

        driver_id VARCHAR(20) NOT NULL,                    -- Driver (can have multiple additional identities)

        identity_number VARCHAR(50) NOT NULL,              -- National ID or passport number
        name VARCHAR(100),                                 -- Name of the person on the ID
        mobile_number VARCHAR(20),                         -- Mobile number of the identity holder
        relation_type VARCHAR(20),                         -- Relation to the driver (e.g., FATHER, SPOUSE)
        identity_type VARCHAR(20) NOT NULL,                -- Type of ID (e.g., NID, PASSPORT)

        identity_front_path VARCHAR(255),                  -- File path/URL to front image
        identity_back_path VARCHAR(255),                   -- File path/URL to back image

        issue_date DATE,                                   -- Date when the document was issued
        expiry_date DATE,                                  -- Expiry date of the document
        issuing_authority VARCHAR(100),                    -- Authority that issued the document

        verification_status VARCHAR(20) DEFAULT 'PENDING', -- PENDING, VERIFIED, REJECTED
        verification_notes TEXT,                           -- Comments or feedback from verifier
        verified_by VARCHAR(50),                           -- Verifier identifier
        verified_at TIMESTAMP WITH TIME ZONE,              -- Verification timestamp

        -- Assignment and expiry tracking
        assignee VARCHAR(50),                              -- Who is assigned to verify
        expire_at TIMESTAMP,                               -- Assignment expiry

        -- Version control
        version INTEGER NOT NULL DEFAULT 1,               -- Version number

        -- Audit fields
        created_by VARCHAR(50),                            -- Record creator
        created_at TIMESTAMP WITH TIME ZONE NOT NULL,      -- Creation timestamp
        updated_by VARCHAR(50),                            -- Last updated by
        updated_at TIMESTAMP WITH TIME ZONE                -- Last update timestamp
);

-- Indexes for lookup performance
CREATE INDEX idx_driver_additional_identity_driver_id
    ON driver_additional_identities(driver_id);

CREATE INDEX idx_driver_additional_identity_verification_status
    ON driver_additional_identities(verification_status);


-- ===========================================================
-- Table: driver_additional_identity_verifications
-- Tracks verification history of additional identities
-- ===========================================================
CREATE TABLE driver_additional_identity_verifications (
        id BIGSERIAL PRIMARY KEY,                      -- Internal audit log ID

        identity_id VARCHAR(20) NOT NULL,              -- Business identity ID

        verification_status VARCHAR(20) NOT NULL,      -- PENDING, VERIFIED, REJECTED
        verification_notes TEXT,                       -- Remarks from verifier
        verified_by VARCHAR(50),                       -- Verified by
        verified_at TIMESTAMP WITH TIME ZONE NOT NULL, -- Time of verification

        -- Audit fields
        created_by VARCHAR(50),                        -- Created by
        created_at TIMESTAMP WITH TIME ZONE NOT NULL   -- When the entry was created
);

-- Index to fetch logs for identity quickly
CREATE INDEX idx_driver_additional_identity_verifications_identity_id
    ON driver_additional_identity_verifications(identity_id);