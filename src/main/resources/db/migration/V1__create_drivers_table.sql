-- V1__create_drivers_table.sql

-- ===========================================
-- Table: drivers
-- ===========================================

CREATE TABLE drivers (
        id BIGSERIAL PRIMARY KEY,
        pid VARCHAR(20) UNIQUE NOT NULL,                        -- TSID (Time-Sorted Unique Identifier)

        -- Contact Information
        country_code            VARCHAR(5),                     -- ISO country code (e.g., "BD")
        mobile_number           VARCHAR(20) UNIQUE,             -- Driver's mobile number
        email                   VARCHAR(100) UNIQUE,            -- Driver's email address

        -- Verification timestamps
        email_verified_at       TIMESTAMP WITH TIME ZONE,       -- Email verification timestamp
        mobile_verified_at      TIMESTAMP WITH TIME ZONE,       -- Mobile verification timestamp

        -- Driver Profile
        full_name               VARCHAR(100),                   -- Full name of the driver (renamed from 'name')
        profile_picture_path    VARCHAR(255),                   -- URL/path to profile picture

        -- Location
        city_code               VARCHAR(20),                    -- Internal city identifier (e.g., "DHK001")
        city_name               VARCHAR(50),                    -- Human-readable city name (e.g., "Dhaka")

        -- Service Type
        service_type_code       VARCHAR(30),                    -- Code for service type (e.g., "CAR", "BIKE")
        service_type_name       VARCHAR(30),                    -- Human-readable service type (e.g., "Car")

        -- Status Fields
        account_status          VARCHAR(20) DEFAULT 'ACTIVE',        -- ACTIVE, INACTIVE, etc.
        registration_status     VARCHAR(30) DEFAULT 'NOT_STARTED',   -- Registration progress
        suspension_status       VARCHAR(20) DEFAULT 'UNSUSPENDED',   -- Suspension flag
        subscription_status     VARCHAR(20) DEFAULT 'INACTIVE',      -- Active subscription flag
        availability_status     VARCHAR(20) DEFAULT 'ONLINE',        -- Driver's current availability
        license_required        BOOLEAN DEFAULT FALSE,               -- License requirement flag

        -- Rating
        rating                  DOUBLE PRECISION DEFAULT 5.0,        -- Driver rating (default 5.0)

        -- Referral System
        referral_code           VARCHAR(20),                         -- Code this driver can share
        used_referral_code      VARCHAR(20),                         -- Code used by this driver during signup

        -- Auditing
        created_by              VARCHAR(50),                         -- Who created this record
        created_at              TIMESTAMP WITH TIME ZONE NOT NULL,   -- Creation timestamp
        updated_by              VARCHAR(50),                         -- Who last updated this record
        updated_at              TIMESTAMP WITH TIME ZONE             -- Last update timestamp
);

-- ===========================================
-- Indexes for optimized queries
-- ===========================================

CREATE INDEX idx_driver_account_status        ON drivers(account_status);
CREATE INDEX idx_driver_city_code             ON drivers(city_code);
CREATE INDEX idx_driver_service_type_code     ON drivers(service_type_code);
CREATE INDEX idx_driver_availability_status   ON drivers(availability_status);
CREATE INDEX idx_driver_city_service_type     ON drivers(city_code, service_type_code);
CREATE INDEX idx_driver_referral_code         ON drivers(referral_code);
CREATE INDEX idx_driver_rating                ON drivers(rating);
