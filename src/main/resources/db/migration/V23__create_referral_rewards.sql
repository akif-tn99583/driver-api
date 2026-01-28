-- V23__create_referral_rewards.sql
-- Create referral rewards table to track reward disbursements

CREATE TABLE IF NOT EXISTS referral_rewards (
  id BIGSERIAL PRIMARY KEY,
  pid VARCHAR(20) UNIQUE NOT NULL,
  referral_id BIGINT NOT NULL,                        -- FK to referrals.id
  slab_id BIGINT NOT NULL,                            -- FK to referral_quest_slabs.id
  amount NUMERIC(12,2) NOT NULL,
  disbursed_timestamp TIMESTAMP WITH TIME ZONE,
  wallet_tx_id VARCHAR(100),
  status VARCHAR(20) NOT NULL DEFAULT 'QUEUED',       -- QUEUED | SUCCESS | FAILED
  created_by VARCHAR(50),
  created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
  updated_by VARCHAR(50),
  updated_at TIMESTAMP WITH TIME ZONE
);

-- Indexes for referral_rewards
CREATE INDEX IF NOT EXISTS idx_refrew_pid ON referral_rewards(pid);
CREATE INDEX IF NOT EXISTS idx_refrew_referral_id ON referral_rewards(referral_id);
CREATE INDEX IF NOT EXISTS idx_refrew_slab_id ON referral_rewards(slab_id);
CREATE INDEX IF NOT EXISTS idx_refrew_status ON referral_rewards(status);
CREATE INDEX IF NOT EXISTS idx_refrew_disbursed ON referral_rewards(disbursed_timestamp);
CREATE INDEX IF NOT EXISTS idx_refrew_wallet_tx ON referral_rewards(wallet_tx_id);

-- Foreign key constraints for referral_rewards
ALTER TABLE referral_rewards
    ADD CONSTRAINT fk_referral_rewards_referral
        FOREIGN KEY (referral_id) REFERENCES referrals (id);

ALTER TABLE referral_rewards
    ADD CONSTRAINT fk_referral_rewards_slab
        FOREIGN KEY (slab_id) REFERENCES referral_quest_slabs (id);
