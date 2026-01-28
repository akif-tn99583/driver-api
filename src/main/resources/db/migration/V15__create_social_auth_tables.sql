-- V15__create_social_auth_tables.sql

-- ===================================================================
--  SOCIAL LOGIN AUTH PROVIDERS TABLE
-- ===================================================================
CREATE TABLE social_login_auth_providers (
                                             id BIGSERIAL PRIMARY KEY,
                                             provider_name VARCHAR(255) NOT NULL UNIQUE
);

-- Insert default social auth providers
INSERT INTO social_login_auth_providers (provider_name) VALUES
                                                            ('GOOGLE.COM'),
                                                            ('FACEBOOK.COM'),
                                                            ('APPLE.COM');

-- ===================================================================
--  DRIVER SOCIAL APPS TABLE
-- ===================================================================
CREATE TABLE driver_social_apps (
                                    id BIGSERIAL PRIMARY KEY,
                                    driver_id BIGINT NOT NULL,
                                    social_id VARCHAR(255) NOT NULL,
                                    social_login_auth_provider_id BIGINT NOT NULL,
                                    verified_at TIMESTAMP WITH TIME ZONE,
                                    created_by VARCHAR(255),
                                    created_at TIMESTAMP WITH TIME ZONE,
                                    updated_by VARCHAR(255),
                                    updated_at TIMESTAMP WITH TIME ZONE,

                                    CONSTRAINT fk_driver_social_app_driver
                                        FOREIGN KEY (driver_id) REFERENCES drivers(id),
                                    CONSTRAINT fk_driver_social_app_social_login_auth_provider
                                        FOREIGN KEY (social_login_auth_provider_id) REFERENCES social_login_auth_providers(id),

                                    -- One social provider per driver
                                    CONSTRAINT uq_driver_social_apps UNIQUE (driver_id, social_login_auth_provider_id),
                                    CONSTRAINT uq_social_id_provider UNIQUE (social_id, social_login_auth_provider_id)
);

-- Performance indexes for driver_social_apps
CREATE INDEX idx_driver_social_apps_driver_id ON driver_social_apps(driver_id);
CREATE INDEX idx_driver_social_apps_social_login_auth_provider_id ON driver_social_apps(social_login_auth_provider_id);
CREATE INDEX idx_driver_social_apps_social_id ON driver_social_apps(social_id);