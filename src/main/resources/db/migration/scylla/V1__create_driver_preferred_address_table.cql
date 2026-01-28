-- V1__create_driver_preferred_address.cql

CREATE TABLE IF NOT EXISTS driver_preferred_address (
    driver_id TEXT,
    id UUID,
    created_at TIMESTAMP,
    display_name TEXT,
    geocode_name TEXT,
    formatted_address TEXT,
    latitude DECIMAL,
    longitude DECIMAL,
    street_number TEXT,
    street_name TEXT,
    city TEXT,
    state TEXT,
    postal_code TEXT,
    country TEXT,
    updated_at TIMESTAMP,
    PRIMARY KEY ((driver_id), id, created_at)
) WITH CLUSTERING ORDER BY (id ASC, created_at DESC);
