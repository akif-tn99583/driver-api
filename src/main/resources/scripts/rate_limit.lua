-- Redis Rate Limiting Script with Sliding Window and Cooldown
-- Returns: {allowed, currentCount, remaining, inCooldown, cooldownResetTime, windowReset}

-- Key definitions
local key = KEYS[1]                 -- Rate limit sliding window key
local lockKey = KEYS[2]             -- Cooldown lock key
local cooldownResetKey = KEYS[3]    -- Cooldown reset timestamp key

-- Parameter definitions
local now = tonumber(ARGV[1])                   -- Current timestamp
local windowStart = tonumber(ARGV[2])           -- Sliding window start time
local maxRequests = tonumber(ARGV[3])           -- Maximum allowed requests
local cooldownSeconds = tonumber(ARGV[4])       -- Cooldown duration in seconds
local timeWindowSeconds = tonumber(ARGV[5])     -- Time window size in seconds

-- Check if currently in cooldown period
if redis.call('EXISTS', lockKey) == 1 then
    local ttl = redis.call('TTL', lockKey)

    -- Handle edge case where key exists but has no expiration
    if ttl == -1 then
        redis.call('EXPIRE', lockKey, cooldownSeconds)
        ttl = cooldownSeconds
    end

    -- Retrieve stored cooldown reset timestamp
    local cooldownReset = tonumber(redis.call('GET', cooldownResetKey)) or 0

    -- Return: blocked due to cooldown
    return {0, 0, 0, 1, cooldownReset, 0}
end
-- If cooldown just ended, clear previous request history
if redis.call('EXISTS', cooldownResetKey) == 0 and redis.call('EXISTS', lockKey) == 0 then
    redis.call('DEL', key)
    redis.call('DEL', key .. ':seq')
end
-- Clean up expired entries from sliding window
redis.call('ZREMRANGEBYSCORE', key, 0, windowStart)

-- Count current requests in sliding window
local currentCount = redis.call('ZCARD', key)

-- Calculate when the sliding window will reset (when oldest entry expires)
local windowReset = 0
if currentCount > 0 then
    local oldest = redis.call('ZRANGE', key, 0, 0, 'WITHSCORES')
    if oldest and #oldest > 1 then
        windowReset = tonumber(oldest[2]) + timeWindowSeconds
    end
end

-- Check if rate limit is exceeded
if currentCount >= maxRequests then
    -- Activate cooldown period
    redis.call('SET', lockKey, 'locked', 'EX', cooldownSeconds)

    -- Store fixed cooldown reset timestamp for consistency
    local cooldownResetTime = now + cooldownSeconds
    redis.call('SET', cooldownResetKey, cooldownResetTime, 'EX', cooldownSeconds)

    -- Return: blocked due to rate limit exceeded
    return {0, currentCount, 0, 1, cooldownResetTime, windowReset}
end

-- Add current request to sliding window
local sequenceKey = key .. ':seq'

-- Defensive programming: ensure sequence key is compatible with INCR
local keyType = redis.call('TYPE', sequenceKey).ok
if keyType ~= 'none' and keyType ~= 'string' then
    return redis.error_reply("WRONGTYPE: " .. sequenceKey .. " must be a string key for INCR")
end

-- Generate unique sequence number with fallback
local success, seq = pcall(function() return redis.call('INCR', sequenceKey) end)
if not success then
    seq = math.random(1000000)  -- Fallback for uniqueness
end

-- Add request to sliding window with unique identifier
redis.call('ZADD', key, now, tostring(now) .. '-' .. tostring(seq))

-- Set expiration with safety buffer to prevent edge cases
redis.call('EXPIRE', key, timeWindowSeconds)
redis.call('EXPIRE', sequenceKey, timeWindowSeconds)

-- Calculate final counts
currentCount = currentCount + 1
local remaining = maxRequests - currentCount

-- Return: request allowed
return {1, currentCount, remaining, 0, 0, windowReset}