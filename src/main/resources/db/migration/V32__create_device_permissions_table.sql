-- Main table for storing device permissions per driver
CREATE TABLE device_permissions (
                                    id BIGSERIAL PRIMARY KEY,
                                    driver_id VARCHAR(20) NOT NULL,

    -- AuditableEntity fields (optional, include if present in your base class)
                                    created_at TIMESTAMP WITHOUT TIME ZONE,
                                    created_by VARCHAR(20),
                                    updated_at TIMESTAMP WITHOUT TIME ZONE,
                                    updated_by VARCHAR(20)
);

-- Collection table for storing multiple enum values per device_permission record
CREATE TABLE device_permission_items (
                                         device_permission_id BIGINT NOT NULL,
                                         permission VARCHAR(30) NOT NULL,

                                         CONSTRAINT fk_device_permission
                                             FOREIGN KEY (device_permission_id)
                                                 REFERENCES device_permissions(id)
                                                 ON DELETE CASCADE
);

-- Optional: Index to optimize lookup by driver_id
CREATE INDEX idx_device_permission_driver_id
    ON device_permissions (driver_id);

-- Optional: Index to optimize enum permission queries
CREATE INDEX idx_device_permission_items_permission
    ON device_permission_items (permission);
