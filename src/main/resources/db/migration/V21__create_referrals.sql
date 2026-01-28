-- V21__create_referrals.sql
-- Create referrals table to track referrer-referee relationships

CREATE TABLE IF NOT EXISTS referrals (
  id BIGSERIAL PRIMARY KEY,
  pid VARCHAR(20) UNIQUE NOT NULL,
  referrer_driver_id VARCHAR(20) NOT NULL,            -- FK to drivers.pid
  referee_driver_id VARCHAR(20),                      -- FK to drivers.pid (nullable until registration)
  quest_config_id BIGINT NOT NULL,                    -- FK to referral_quest_configs.id
  status VARCHAR(20) NOT NULL DEFAULT 'REGISTERED',   -- REGISTERED | ONGOING | INACTIVE | COMPLETED
  signup_timestamp TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
  expiry_timestamp TIMESTAMP WITH TIME ZONE,
  created_by VARCHAR(50),
  created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
  updated_by VARCHAR(50),
  updated_at TIMESTAMP WITH TIME ZONE
);

-- Indexes for referrals
CREATE INDEX IF NOT EXISTS idx_referrals_pid ON referrals(pid);
CREATE INDEX IF NOT EXISTS idx_referrals_referrer ON referrals(referrer_driver_id);
CREATE INDEX IF NOT EXISTS idx_referrals_referee ON referrals(referee_driver_id);
CREATE INDEX IF NOT EXISTS idx_referrals_status ON referrals(status);
CREATE INDEX IF NOT EXISTS idx_referrals_quest_config_id ON referrals(quest_config_id);
CREATE INDEX IF NOT EXISTS idx_referrals_expiry ON referrals(expiry_timestamp);

-- Foreign key constraint for referrals
ALTER TABLE referrals
    ADD CONSTRAINT fk_referrals_quest_config
        FOREIGN KEY (quest_config_id) REFERENCES referral_quest_configs (id);
