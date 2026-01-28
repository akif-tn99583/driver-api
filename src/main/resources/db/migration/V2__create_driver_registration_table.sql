-- V2__create_driver_registration_tables.sql

-- ===========================================
-- Table: driver_registration
-- ===========================================
CREATE TABLE driver_registration (
        id BIGSERIAL PRIMARY KEY,
        pid VARCHAR(20) UNIQUE NOT NULL,                        -- TSID (Time-Sorted Unique Identifier)

        driver_id VARCHAR(20) UNIQUE NOT NULL,
        -- One-to-one relation with driver

        current_step INTEGER,             -- Current registration step number
        completed_at TIMESTAMP,           -- Final registration completion time (nullable)

        -- Auditing
        created_by VARCHAR(50),                               -- Creator user/system
        created_at TIMESTAMP WITH TIME ZONE NOT NULL,         -- Record creation timestamp
        updated_by VARCHAR(50),                               -- Updater user/system
        updated_at TIMESTAMP WITH TIME ZONE                   -- Last update timestamp
);

-- Indexes for driver_registration
CREATE INDEX idx_driver_registration_pid        ON driver_registration(pid);
CREATE INDEX idx_driver_registration_completed ON driver_registration(completed_at);


-- ===========================================
-- Table: registration_steps
-- ===========================================
CREATE TABLE registration_steps (
        id BIGSERIAL PRIMARY KEY,
        driver_registration_id BIGINT NOT NULL,
        pid VARCHAR(20) UNIQUE NOT NULL,                        -- TSID (Time-Sorted Unique Identifier)

        step_name VARCHAR(100),              -- Step description (e.g., "Personal Info")
        step_order INTEGER,                  -- Execution order of this step
        is_completed BOOLEAN DEFAULT FALSE,  -- Step completion status
        completed_at TIMESTAMP,              -- When this step was completed

        -- Auditing
        created_by VARCHAR(50),                               -- Creator user/system
        created_at TIMESTAMP WITH TIME ZONE NOT NULL,         -- Step creation timestamp
        updated_by VARCHAR(50),                               -- Updater user/system
        updated_at TIMESTAMP WITH TIME ZONE                   -- Last update timestamp
);

-- Indexes for registration_steps
CREATE INDEX idx_steps_registration_id         ON registration_steps(driver_registration_id);
CREATE INDEX idx_steps_pid                 ON registration_steps(pid);
CREATE INDEX idx_steps_order_completion        ON registration_steps(driver_registration_id, step_order, is_completed);