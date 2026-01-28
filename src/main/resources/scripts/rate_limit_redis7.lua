-- Redis 7.x compatible sliding window rate limit script
-- KEYS[1]: rate limit key
-- KEYS[2]: cooldown lock key
-- KEYS[3]: cooldown reset key
-- ARGV[1]: current timestamp (seconds)
-- ARGV[2]: window start timestamp
-- ARGV[3]: max requests
-- ARGV[4]: cooldown seconds
-- ARGV[5]: time window seconds

-- Redis 7.x compatibility: Enable command replication for deterministic behavior
if redis.replicate_commands then
    redis.replicate_commands()
end

-- Input validation with detailed error handling
local function validateInputs()
    -- Validate keys
    if not KEYS[1] or KEYS[1] == "" then return false, "Missing main key" end
    if not KEYS[2] or KEYS[2] == "" then return false, "Missing lock key" end
    if not KEYS[3] or KEYS[3] == "" then return false, "Missing reset key" end

    -- Validate arguments
    for i = 1, 5 do
        if not ARGV[i] or ARGV[i] == "" then
            return false, "Missing argument " .. i
        end
    end

    return true, "OK"
end

-- Validate inputs
local isValid, errorMsg = validateInputs()
if not isValid then
    -- Return error state
    return {0, 0, 0, 0, 0, 0}
end

-- Extract and validate parameters
local key = KEYS[1]
local lockKey = KEYS[2]
local cooldownResetKey = KEYS[3]

local now = tonumber(ARGV[1])
local windowStart = tonumber(ARGV[2])
local maxRequests = tonumber(ARGV[3])
local cooldownSeconds = tonumber(ARGV[4])
local timeWindowSeconds = tonumber(ARGV[5])

-- Enhanced parameter validation
if not now or now <= 0 then return {0, 0, 0, 0, 0, 0} end
if not windowStart or windowStart <= 0 then return {0, 0, 0, 0, 0, 0} end
if not maxRequests or maxRequests <= 0 then return {0, 0, 0, 0, 0, 0} end
if not cooldownSeconds or cooldownSeconds < 0 then return {0, 0, 0, 0, 0, 0} end
if not timeWindowSeconds or timeWindowSeconds <= 0 then return {0, 0, 0, 0, 0, 0} end

-- Safe Redis operation wrapper for Redis 7.x
local function safeCall(command, ...)
    local success, result = pcall(redis.call, command, ...)
    if not success then
        -- Redis 7.x: Use structured logging if available
        if redis.log and redis.LOG_WARNING then
            redis.log(redis.LOG_WARNING, "Command failed: " .. command .. " - " .. tostring(result))
        end
        return nil
    end
    return result
end

-- Initialize variables
local inCooldown = 0
local cooldownReset = 0
local cooldownJustExpired = false

-- Check if currently in cooldown
local lockExists = safeCall('EXISTS', lockKey)
if lockExists == 1 then
    local cooldownResetStr = safeCall('GET', cooldownResetKey)

    if cooldownResetStr then
        cooldownReset = tonumber(cooldownResetStr) or 0

        if now >= cooldownReset then
            -- Cooldown has expired, clean up and mark as just expired
            safeCall('DEL', lockKey)
            safeCall('DEL', cooldownResetKey)
            inCooldown = 0
            cooldownJustExpired = true
        else
            -- Still in cooldown period
            inCooldown = 1
            local currentCount = safeCall('ZCARD', key) or 0
            return {0, currentCount, 0, 1, cooldownReset, now + timeWindowSeconds}
        end
    end
end

-- Clean up old entries from the sliding window
safeCall('ZREMRANGEBYSCORE', key, '-inf', windowStart)

-- If cooldown just expired, we need to ensure we don't immediately trigger another cooldown
-- by checking if the remaining entries in the window would still exceed the limit
if cooldownJustExpired then
    -- After cleaning old entries, check if we still have too many requests in the current window
    local currentCount = safeCall('ZCARD', key) or 0

    -- If we still have max requests in the window, we shouldn't add another one immediately
    -- but we also shouldn't set another cooldown since one just expired
    if currentCount >= maxRequests then
        -- Find the oldest entry in the current window to determine when we can accept new requests
        local oldestEntries = safeCall('ZRANGE', key, 0, 0, 'WITHSCORES')
        local nextAvailableTime = now + 1 -- Default to 1 second later

        if oldestEntries and #oldestEntries >= 2 then
            local oldestTimestamp = tonumber(oldestEntries[2])
            if oldestTimestamp then
                -- The window will have space when the oldest entry expires
                nextAvailableTime = oldestTimestamp + timeWindowSeconds + 1
            end
        end

        -- Return not allowed, but don't set cooldown
        return {0, currentCount, 0, 0, 0, nextAvailableTime}
    end
else
    -- Normal operation - get current request count
    local currentCount = safeCall('ZCARD', key) or 0

    -- Check if adding this request would exceed the limit
    if currentCount >= maxRequests then
        -- Limit exceeded, set cooldown
        cooldownReset = now + cooldownSeconds

        -- Redis 7.x compatible SET with expiration
        safeCall('SET', lockKey, '1', 'EX', cooldownSeconds)
        safeCall('SET', cooldownResetKey, tostring(cooldownReset), 'EX', cooldownSeconds)

        return {0, currentCount, 0, 1, cooldownReset, now + timeWindowSeconds}
    end
end

-- At this point, we can safely add the request
local currentCount = safeCall('ZCARD', key) or 0

-- Add the current request to the sliding window
-- Create a unique member identifier for this request
local requestMember
if redis.sha1hex then
    -- Redis 7.x: Use deterministic hash for replication safety
    requestMember = redis.sha1hex(tostring(now) .. ":" .. key .. ":" .. tostring(math.random(1000000)))
else
    -- Fallback for older versions
    requestMember = tostring(now) .. ":" .. tostring(math.random(1000000))
end

safeCall('ZADD', key, now, requestMember)

-- Set expiration for the main key with buffer time
local expirationTime = timeWindowSeconds + cooldownSeconds + 60
safeCall('EXPIRE', key, expirationTime)

-- Calculate the response values
local newCount = currentCount + 1
local remaining = math.max(0, maxRequests - newCount)
local windowReset = now + timeWindowSeconds

-- Return success: [allowed, currentCount, remaining, inCooldown, cooldownReset, windowReset]
return {1, newCount, remaining, 0, 0, windowReset}