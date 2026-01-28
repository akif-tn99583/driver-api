-- V17__create_driver_preferred_address_table.sql

CREATE TABLE IF NOT EXISTS driver_preferred_address (
    id BIGSERIAL PRIMARY KEY,
    driver_id VARCHAR(255) NOT NULL,
    address_id UUID NOT NULL,
    reset_at TIMESTAMP,
    reset BOOLEAN DEFAULT FALSE,
-- Auditing fields
    created_by VARCHAR(50),                                    -- Who created the record
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,              -- When the record was created
    updated_by VARCHAR(50),                                    -- Who last updated
    updated_at TIMESTAMP WITH TIME ZONE                        -- When it was last updatedEFAULT CURRENT_TIMESTAMP,
);

-- Create indexes for efficient querying
CREATE INDEX IF NOT EXISTS idx_driver_preferred_address_driver_id ON driver_preferred_address (driver_id);
CREATE INDEX IF NOT EXISTS idx_driver_preferred_address_address_id ON driver_preferred_address (address_id);
CREATE INDEX IF NOT EXISTS idx_driver_preferred_address_reset ON driver_preferred_address (reset);
CREATE INDEX IF NOT EXISTS idx_driver_preferred_address_driver_reset ON driver_preferred_address (driver_id, reset);
