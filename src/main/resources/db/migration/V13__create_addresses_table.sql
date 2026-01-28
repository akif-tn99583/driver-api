-- V13__create_addresses_table.sql

CREATE TABLE addresses (
                           id BIGSERIAL PRIMARY KEY,                           -- Auto-incremented unique identifier for each address

                           driver_id VARCHAR(50) NOT NULL,                     -- Reference to the driver's unique ID
                           address_type_id BIGINT NOT NULL,                    -- Reference to address_types table (e.g., home, work)

                           group_name VARCHAR(100),                            -- Logical grouping name (e.g., "Office Group")
                           display_name VARCHAR(150),                          -- User-friendly display name
                           geocode_name VARCHAR(255),                          -- Location name returned by geocoder service
                           formatted_address TEXT,                             -- Full formatted address string

                           latitude NUMERIC(10, 7),                            -- Latitude with ~1.1cm precision
                           longitude NUMERIC(10, 7),                           -- Longitude with ~1.1cm precision

                           street_number VARCHAR(50),                          -- Street number (e.g., 123)
                           street_name VARCHAR(255),                           -- Name of the street (e.g., Main Street)
                           city VARCHAR(100),                                  -- City or locality
                           state VARCHAR(100),                                 -- State or province
                           postal_code VARCHAR(20),                            -- ZIP or postal code
                           country VARCHAR(100),                               -- Country name or code

                           priority INTEGER DEFAULT 1,                         -- Priority used for sorting addresses (lower is higher priority)
                           is_active BOOLEAN NOT NULL DEFAULT TRUE,            -- Soft delete or activation flag

                           created_by VARCHAR(50),                             -- Username or system actor who created the record
                           created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP, -- Record creation timestamp
                           updated_by VARCHAR(50),                             -- Username or system actor who last updated the record
                           updated_at TIMESTAMP WITH TIME ZONE,                -- Record last update timestamp

    -- Foreign key constraint to address_types table
                           CONSTRAINT fk_address_type
                               FOREIGN KEY (address_type_id)
                                   REFERENCES address_types(id)
                                   ON DELETE RESTRICT
);

-- Performance indexes
-- For looking up all addresses for a given driver
CREATE INDEX idx_addresses_driver_id
    ON addresses(driver_id);

-- For filtering by address type
CREATE INDEX idx_addresses_address_type_id
    ON addresses(address_type_id);

-- For combined lookups like "driver's home address"
CREATE INDEX idx_addresses_addr_type
    ON addresses(driver_id, address_type_id);

-- For filtering by active status
CREATE INDEX idx_addresses_is_active
    ON addresses(is_active);

-- For location-based queries
CREATE INDEX idx_addresses_lat_lng
    ON addresses(latitude, longitude);