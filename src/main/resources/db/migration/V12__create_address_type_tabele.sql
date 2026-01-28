-- V12__create_address_types_table.sql

CREATE TABLE address_types (
                               id BIGSERIAL PRIMARY KEY,

                               name VARCHAR(50) NOT NULL UNIQUE,                     -- Address type code (e.g., HOME, WORK)
                               display_name VARCHAR(100),                            -- Custom display name for the address type
                               use_type_as_display_name BOOLEAN DEFAULT FALSE,       -- Whether to use name as the display
                               is_system_type BOOLEAN DEFAULT FALSE,                 -- If this type is system-defined
                               max_limit INTEGER NOT NULL DEFAULT 1,                 -- Maximum number of addresses allowed for this type

    -- Audit fields
                               created_by VARCHAR(50),
                               created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               updated_by VARCHAR(50),
                               updated_at TIMESTAMP WITH TIME ZONE                    -- Nullable for new records
);

-- Add comment for clarity
COMMENT ON COLUMN address_types.max_limit IS 'Maximum number of addresses a driver can save for this address type';

-- Insert seed data for predefined address types
INSERT INTO address_types (
    name,
    display_name,
    use_type_as_display_name,
    is_system_type,
    max_limit,
    created_by,
    created_at
) VALUES
      ('HOME', 'Home', true, true, 1, 'system', CURRENT_TIMESTAMP),
      ('WORK', 'Work', true, true, 1, 'system', CURRENT_TIMESTAMP),
      ('SAVED', 'Saved Places', false, true, 20, 'system', CURRENT_TIMESTAMP);