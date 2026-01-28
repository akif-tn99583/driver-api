-- V19__create_referral_quest_configs.sql
-- Create referral quest configuration table

CREATE TABLE IF NOT EXISTS referral_quest_configs (
  id BIGSERIAL PRIMARY KEY,
  pid VARCHAR(20) UNIQUE NOT NULL,                    -- TSID-like business id
  config_name VARCHAR(100) NOT NULL,                  -- Avoided 'name' keyword
  start_rule VARCHAR(100),                            -- e.g., "Start at referral signup"
  duration_hours INTEGER NOT NULL,
  effective_from TIMESTAMP WITH TIME ZONE,
  effective_to TIMESTAMP WITH TIME ZONE,
  created_by VARCHAR(50),
  created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
  updated_by VARCHAR(50),
  updated_at TIMESTAMP WITH TIME ZONE
);

-- Indexes for referral_quest_configs
CREATE INDEX IF NOT EXISTS idx_rqc_pid ON referral_quest_configs(pid);
CREATE INDEX IF NOT EXISTS idx_rqc_effective ON referral_quest_configs(effective_from, effective_to);
CREATE INDEX IF NOT EXISTS idx_rqc_config_name ON referral_quest_configs(config_name);
