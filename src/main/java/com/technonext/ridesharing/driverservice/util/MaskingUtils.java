package com.technonext.ridesharing.driverservice.util;

import org.springframework.stereotype.Component;

import static com.technonext.ridesharing.driverservice.constant.AppConstants.*;

@Component
public class MaskingUtils {

    private MaskingUtils() {
        // Prevent instantiation
    }

    /**
     * Masks a mobile number for secure logging
     */
    public String maskMobileNumber(String mobileNumber) {
        if (mobileNumber == null || mobileNumber.length() <= MOBILE_NUMBER_VISIBLE_DIGITS) {
            return MOBILE_MASK_PATTERN;
        }
        return String.format("%s%s",
                MOBILE_MASK_PATTERN,
                mobileNumber.substring(Math.max(0, mobileNumber.length() - MOBILE_NUMBER_VISIBLE_DIGITS)));
    }

    /**
     * Masks an email address for secure logging.
     * Ensures exactly {@value 'EMAIL_VISIBLE_PREFIX_LENGTH'} characters from local part are shown,
     * padding with 'x' if necessary.
     *
     * Example: imamhasan@gmail.com -> ima***@gmail.com
     *          ab@gmail.com        -> abx***@gmail.com
     */
    public String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return EMAIL_DEFAULT_MASK;
        }

        String[] parts = email.split("@", 2);
        String localPart = parts[0];
        String domainPart = parts[1];

        // Pad local part if less than visible length
        String paddedLocal = String.format("%-" + EMAIL_VISIBLE_PREFIX_LENGTH + "s", localPart).replace(' ', 'x');
        String visiblePrefix = paddedLocal.substring(0, EMAIL_VISIBLE_PREFIX_LENGTH);

        return String.format("%s%s@%s", visiblePrefix, EMAIL_MASK_PATTERN, domainPart);
    }



    /**
     * Masks a Redis key by hiding the prefix and showing only the last few characters.
     * Useful for safely logging Redis keys without exposing sensitive info.
     *
     * @param redisKey Redis key string
     * @return Masked Redis key string with only suffix visible
     */
    public String maskRedisKey(String redisKey) {
        if (redisKey == null || redisKey.length() <= REDIS_KEY_VISIBLE_SUFFIX_LENGTH) {
            return REDIS_KEY_MASK_PATTERN;
        }
        return REDIS_KEY_MASK_PATTERN + redisKey.substring(redisKey.length() - REDIS_KEY_VISIBLE_SUFFIX_LENGTH);
    }
}
