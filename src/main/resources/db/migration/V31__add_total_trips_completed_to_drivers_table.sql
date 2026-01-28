-- V31__add_total_trips_completed_to_drivers_table.sql

ALTER TABLE drivers
    ADD COLUMN total_trips_completed int DEFAULT 0 NOT NULL;