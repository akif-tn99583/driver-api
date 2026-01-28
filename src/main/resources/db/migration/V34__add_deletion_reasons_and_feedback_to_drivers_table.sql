-- V34__add_deletion_reasons_and_feedback_to_drivers_table.sql

-- Add deletion_reasons column to drivers table (stores JSON array of deletion reasons)
ALTER TABLE drivers
ADD COLUMN deletion_reasons TEXT;

-- Add deletion_feedback column to drivers table (stores optional feedback text)
ALTER TABLE drivers
ADD COLUMN deletion_feedback TEXT;

