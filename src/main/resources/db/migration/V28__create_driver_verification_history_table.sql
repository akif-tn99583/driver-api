-- V26__create_driver_verification_history_table.sql

CREATE TABLE driver_verification_history (
    id BIGSERIAL PRIMARY KEY,
    driver_id VARCHAR(20),
    verified_by VARCHAR(50)
);