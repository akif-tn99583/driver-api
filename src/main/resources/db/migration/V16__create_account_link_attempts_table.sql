-- V16__create_account_link_attempts_table.sql

CREATE TABLE account_link_attempts (
                                       id BIGSERIAL PRIMARY KEY,
                                       driver_id BIGINT NOT NULL,
                                       pending_registration_id BIGINT,
                                       mobile_number VARCHAR(20) NOT NULL,
                                       status VARCHAR(30) NOT NULL,
                                       submitted_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
                                       confirmed_at TIMESTAMP WITH TIME ZONE,
                                       created_by VARCHAR(255),
                                       created_at TIMESTAMP WITH TIME ZONE,
                                       updated_by VARCHAR(255),
                                       updated_at TIMESTAMP WITH TIME ZONE,

                                       CONSTRAINT fk_account_link_driver
                                           FOREIGN KEY (driver_id) REFERENCES drivers(id),
                                       CONSTRAINT fk_account_link_pending_reg
                                           FOREIGN KEY (pending_registration_id) REFERENCES pending_registrations(id)
);

-- Performance indexes for efficient lookups
CREATE INDEX idx_account_link_attempts_driver_id ON account_link_attempts(driver_id);
CREATE INDEX idx_account_link_attempts_pending_registration_id ON account_link_attempts(pending_registration_id);
CREATE INDEX idx_account_link_attempts_mobile_number ON account_link_attempts(mobile_number);
CREATE INDEX idx_account_link_attempts_status ON account_link_attempts(status);
CREATE INDEX idx_account_link_attempts_submitted_at ON account_link_attempts(submitted_at);