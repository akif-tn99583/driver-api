package com.technonext.ridesharing.driverservice.constant;


public class AppConstants {

    public final static String USER_KEY_PREFIX = "user";
    public final static String DRIVER_KEY_PREFIX = "driver";
    public final static String ADMIN_KEY_PREFIX = "admin";

    // session
    public static final String PREFIX_BLACKLIST = ":blacklisted:";
    // OTP
    public static final String OTP_KEY_PATTERN = "otp:driver:%s:%s";
    public static final String OTP = "OTP";
    public static final String OTP_GENERATED_AT = "generatedAt";
    public static final String OTP_HASH_ALGORITHM = "SHA-256";
    public static final String OTP_HASH_SALT_PREFIX = "otp_salt_";
    public static final char DIGIT_ZERO = '0';
    public static final char DIGIT_ONE = '1';
    public static final int DIGIT_NINE = 9;
    public static final int MIN_INTERVAL_OTP_REQUEST = 60;
    public static final String INCORRECT_OTP_ATTEMPT_KEY_PATTERN = "otp:incorrect_attempt:%s:%s";
    public static final String INCORRECT_OTP_ATTEMPT_COOLDOWN_KEY_PATTERN = "otp:incorrect_attempt_cooldown:%s:%s";

    // Rate Limiting
    public static final String ENTITY_RATE_LIMIT = "RATE LIMIT";
    public static final String RATE_LIMIT = "rate:limit:";
    public static final String RATE_LIMIT_MOBILE = "mobile:";
    public static final String RATE_LIMIT_DEVICE = "device:";
    public static final String COOLDOWN_LOCK = ":cooldown:lock";
    public static final String COOLDOWN_RESET = ":cooldown:reset";
    public static final String SECONDS = "sec";

    // Account Status
    public static final String REGISTRATION_REQUIRED = "REGISTRATION_REQUIRED";


    // social login
    public static final String GOOGLE = "google";
    public static final String FACEBOOK = "facebook";
    public static final String IDENTITIES = "identities";
    public static final String FIREBASE = "firebase";
    public static final String SIGN_IN_PROVIDER = "sign_in_provider";
    public static final String FIREBASE_TOKEN_AUTH_PROVIDER_GOOGLE = "GOOGLE.COM";
    public static final String FIREBASE_TOKEN_AUTH_PROVIDER_FACEBOOK = "FACEBOOK.COM";
    public static final String FIREBASE_TOKEN_AUTH_PROVIDER_EMAIL = "EMAIL";


    // Config constants
    public static final String CONFIG_VERSION = "1.0.0";
    public static final String FLAG_URL_TEMPLATE = "https://flagsapi.com/%s/flat/24.png";
    public static final String TERMS_URL = "https://example.com/terms";
    public static final String PRIVACY_POLICY_URL = "https://example.com/privacy";
    public static final String ONBOARDING_IMAGE_URL = "https://drive.google.com/uc?export=view&id=1WT1rS3IsQx3kCfV4uOnPCGQepJ0z5lfb";

    // Masking
    public static final int[] MODULUS = {0, 10, 100, 1000, 10000, 100000, 1000000, 10000000, 100000000};
    public static final int MOBILE_NUMBER_VISIBLE_DIGITS = 4;
    public static final int EMAIL_VISIBLE_PREFIX_LENGTH = 4;
    public static final String MOBILE_MASK_PATTERN = "****";
    public static final String EMAIL_DEFAULT_MASK = "XXX****@XXXX";
    public static final String EMAIL_MASK_PATTERN = "****";
    public static final int REDIS_KEY_VISIBLE_SUFFIX_LENGTH = 6;
    public static final String REDIS_KEY_MASK_PATTERN = "****";

    //Limit
    public static final int EXPIRATION_DATE_LIMIT_DAYS = 30;

    private AppConstants() {
        // Private constructor to prevent instantiation
        
    }
}