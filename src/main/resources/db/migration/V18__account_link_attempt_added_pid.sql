-- Step 1: Add the pid column as nullable
ALTER TABLE account_link_attempts
ADD COLUMN pid VARCHAR(20);

-- Step 2: Populate pid for existing rows (truncated to 20 chars)
UPDATE account_link_attempts
SET pid = substring(gen_random_uuid()::text from 1 for 20)
WHERE pid IS NULL;

-- Step 3: Alter column to NOT NULL
ALTER TABLE account_link_attempts
ALTER COLUMN pid SET NOT NULL;

-- Step 4: Create a unique index on pid
CREATE UNIQUE INDEX idx_account_link_attempts_pid
ON account_link_attempts(pid);
