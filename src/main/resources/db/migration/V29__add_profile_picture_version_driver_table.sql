ALTER TABLE drivers
    ADD COLUMN IF NOT EXISTS profile_picture_version INT DEFAULT 1;