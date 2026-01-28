-- V33__add_deletion_request_fields.sql

-- Add deletion_requested_at column to drivers table
ALTER TABLE drivers
ADD COLUMN deletion_requested_at TIMESTAMP WITH TIME ZONE;

-- Create index on deletion_requested_at for scheduled job queries
CREATE INDEX idx_driver_deletion_requested_at ON drivers(deletion_requested_at) WHERE deletion_requested_at IS NOT NULL;

