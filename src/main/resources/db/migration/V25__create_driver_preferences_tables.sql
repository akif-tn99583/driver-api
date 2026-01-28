-- Categories table
CREATE TABLE IF NOT EXISTS categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    icon_url VARCHAR(1024)
);

-- Preferences table
CREATE TABLE IF NOT EXISTS preferences (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    icon_url VARCHAR(1024)
);

-- Service category rules table
CREATE TABLE IF NOT EXISTS service_category_rules (
    id BIGSERIAL PRIMARY KEY,
    service_type VARCHAR(64) NOT NULL,
    category_id BIGINT NOT NULL REFERENCES categories(id),
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    is_selected BOOLEAN NOT NULL DEFAULT FALSE
);

-- Category preference rules table
CREATE TABLE IF NOT EXISTS category_preference_rules (
    id BIGSERIAL PRIMARY KEY,
    preference_id BIGINT NOT NULL REFERENCES preferences(id),
    service_category_rule_id BIGINT NOT NULL REFERENCES service_category_rules(id),
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    is_selected BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX IF NOT EXISTS idx_service_category_rules_service_type ON service_category_rules(service_type);
CREATE INDEX IF NOT EXISTS idx_service_category_rules_category_id ON service_category_rules(category_id);
CREATE INDEX IF NOT EXISTS idx_category_preference_rules_scr_id ON category_preference_rules(service_category_rule_id);
CREATE INDEX IF NOT EXISTS idx_category_preference_rules_pref_id ON category_preference_rules(preference_id);


