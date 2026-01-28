-- V20__create_referral_quest_slabs.sql
-- Create referral quest slabs table with reward configurations

CREATE TABLE IF NOT EXISTS referral_quest_slabs (
  id BIGSERIAL PRIMARY KEY,
  pid VARCHAR(20) UNIQUE NOT NULL,
  quest_config_id BIGINT NOT NULL,                    -- FK to referral_quest_configs.id
  target_trips INTEGER,
  target_hours INTEGER,                               -- optional
  reward_amount NUMERIC(12,2) NOT NULL,
  currency_code VARCHAR(3) NOT NULL DEFAULT 'BDT',    -- Currency per quest slab
  window_label VARCHAR(50),
  created_by VARCHAR(50),
  created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
  updated_by VARCHAR(50),
  updated_at TIMESTAMP WITH TIME ZONE
);

-- Indexes for referral_quest_slabs
CREATE INDEX IF NOT EXISTS idx_rqs_pid ON referral_quest_slabs(pid);
CREATE INDEX IF NOT EXISTS idx_rqs_quest_config_id ON referral_quest_slabs(quest_config_id);
CREATE INDEX IF NOT EXISTS idx_rqs_currency ON referral_quest_slabs(currency_code);
CREATE INDEX IF NOT EXISTS idx_rqs_target_trips ON referral_quest_slabs(target_trips);

-- Foreign key constraint for referral_quest_slabs
ALTER TABLE referral_quest_slabs
    ADD CONSTRAINT fk_referral_slabs_quest_config
        FOREIGN KEY (quest_config_id) REFERENCES referral_quest_configs (id);
