-- V5__create_driver_licenses_tables.sql

-- ============================================
-- Table: driver_licenses
-- Stores each driver's license information
-- ============================================
CREATE TABLE driver_licenses (
        id BIGSERIAL PRIMARY KEY,                     -- Internal unique ID
        pid VARCHAR(20) UNIQUE NOT NULL,              -- TSID (Time-Sorted Unique Identifier)

        driver_id VARCHAR(20) NOT NULL,               -- Driver (can have multiple licenses)
        license_number VARCHAR(50) NOT NULL,          -- Official license number
        license_type VARCHAR(20) NOT NULL,            -- Type (e.g., BIKE, CAR)

        license_front_path VARCHAR(255),              -- Front image path or URL
        license_back_path  VARCHAR(255),              -- Back image path or URL

        issue_date DATE,                              -- Date of issuance
        expiry_date DATE,                             -- Date of expiration
        issuing_authority VARCHAR(100),               -- Authority that issued the license

        verification_status VARCHAR(20) DEFAULT 'PENDING',  -- Status: PENDING / VERIFIED / REJECTED
        verification_notes TEXT,                      -- Optional notes from verifier
        verified_by VARCHAR(50),                      -- Who verified it
        verified_at TIMESTAMP WITH TIME ZONE,         -- When verification occurred

        -- Assignment and expiry tracking
        assignee VARCHAR(50),                         -- Who is assigned to verify
        expire_at TIMESTAMP,                          -- Assignment expiry

        -- Version control
        version INTEGER NOT NULL DEFAULT 1,          -- Version number

        -- Audit Fields
        created_by VARCHAR(50),                       -- Record creator
        created_at TIMESTAMP WITH TIME ZONE NOT NULL, -- Creation timestamp
        updated_by VARCHAR(50),                       -- Record last updater
        updated_at TIMESTAMP WITH TIME ZONE           -- Last update timestamp
);

-- Indexes
CREATE INDEX idx_driver_license_driver_id ON driver_licenses(driver_id);
CREATE INDEX idx_driver_license_verification_status ON driver_licenses(verification_status);

-- ============================================
-- Table: driver_license_verifications
-- Stores verification history per license_id
-- ============================================
CREATE TABLE driver_license_verifications (
        id BIGSERIAL PRIMARY KEY,                      -- Internal log ID

        license_id VARCHAR(20) NOT NULL,               -- Business ID of license (not FK)
        verification_status VARCHAR(20) NOT NULL,      -- Status at that time
        verification_notes TEXT,                       -- Reason or comments
        verified_by VARCHAR(50),                       -- Who did it
        verified_at TIMESTAMP WITH TIME ZONE NOT NULL, -- When it was done

        -- Audit Fields
        created_by VARCHAR(50),                        -- Log creator
        created_at TIMESTAMP WITH TIME ZONE NOT NULL   -- Log timestamp
);

-- Index for querying logs
CREATE INDEX idx_driver_license_verifications_license_id
    ON driver_license_verifications(license_id);