-- V22__create_referral_progress.sql
-- Create referral progress tracking table

CREATE TABLE IF NOT EXISTS referral_progress (
  id BIGSERIAL PRIMARY KEY,
  pid VARCHAR(20) UNIQUE NOT NULL,
  referral_id BIGINT NOT NULL,                        -- FK to referrals.id
  trips_completed INTEGER NOT NULL DEFAULT 0,
  online_minutes INTEGER NOT NULL DEFAULT 0,
  last_calculation_timestamp TIMESTAMP WITH TIME ZONE,
  as_of_date DATE NOT NULL,
  created_by VARCHAR(50),
  created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
  updated_by VARCHAR(50),
  updated_at TIMESTAMP WITH TIME ZONE
);

-- Indexes for referral_progress
CREATE INDEX IF NOT EXISTS idx_refprog_pid ON referral_progress(pid);
CREATE INDEX IF NOT EXISTS idx_refprog_referral_id ON referral_progress(referral_id);
CREATE INDEX IF NOT EXISTS idx_refprog_as_of ON referral_progress(as_of_date);
CREATE INDEX IF NOT EXISTS idx_refprog_trips ON referral_progress(trips_completed);
CREATE INDEX IF NOT EXISTS idx_refprog_online_minutes ON referral_progress(online_minutes);

-- Foreign key constraint for referral_progress
ALTER TABLE referral_progress
    ADD CONSTRAINT fk_referral_progress_referral
        FOREIGN KEY (referral_id) REFERENCES referrals (id);
