-- V3_create_driver_verification_qa.cql

CREATE TABLE IF NOT EXISTS driver_verification_qa (
    id UUID,
    verified_at timestamp,
    driver_verification_history_id text,
    question text,
    answer text,
    comment text,
    verified_by text,
    PRIMARY KEY ((id), verified_at)
);