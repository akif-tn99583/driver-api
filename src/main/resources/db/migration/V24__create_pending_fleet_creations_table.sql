-- V24__create_pending_fleet_creations_table.sql

CREATE TABLE pending_fleet_creations (
    id BIGSERIAL PRIMARY KEY,                       -- auto-incrementing primary key
    driver_id VARCHAR(20) NOT NULL,                -- driver identifier
    mobile_number VARCHAR(20) NOT NULL,            -- driver's mobile number
    failure_reason VARCHAR(500),                   -- reason fleet creation failed

    -- Auditing
    created_by VARCHAR(25),                        -- who created this record
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,  -- creation timestamp
    updated_by VARCHAR(25),                        -- who last updated this record
    updated_at TIMESTAMP WITH TIME ZONE           -- last update timestamp
);
