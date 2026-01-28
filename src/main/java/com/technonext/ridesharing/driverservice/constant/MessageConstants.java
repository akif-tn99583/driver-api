package com.technonext.ridesharing.driverservice.constant;

public class MessageConstants {

    /**
     * Validation-related message constants for DTOs
     */
    public static final class Validation {
        public static final String MOBILE_NUMBER_REQUIRED = "Mobile number is required";
        public static final String DEVICE_ID_REQUIRED = "Device ID is required";
        public static final String OTP_REQUIRED = "OTP is required";
        public static final String PROVIDER_REQUIRED = "Provider must not be blank";
        public static final String ID_TOKEN_REQUIRED = "Firebase idToken must not be blank";
        public static final String REFRESH_TOKEN_REQUIRED = "Refresh Token is required";
        public static final String DEVICE_TYPE_REQUIRED = "Device type is required";
        public static final String OS_VERSION_REQUIRED = "OS version is required";
        public static final String APP_VERSION_REQUIRED = "App version is required";
        public static final String PREFERRED_LANGUAGE_REQUIRED = "Preferred language is required";
        public static final String COUNTRY_REQUIRED = "Country is required";
        public static final String LOGIN_SESSION_ID_REQUIRED = "Login session ID is required";
        public static final String EMAIL_REQUIRED = "Email is required";
        public static final String INVALID_EMAIL = "Invalid email";
        public static final String REQUIRED_LOGIN_IDENTIFIER = "Required login identifier";
        public static final String REQUIRED_IDENTIFIER_TYPE = "Required identifier type";
        public static final String DRIVER_ID_REQUIRED = "Driver ID is required";
        public static final String RESPONSE_STATUS_REQUIRED = "Response status required";
        public static final String REQUIRED_WANT_TO_LINK = "Required want to link?";
        public static final String ACCOUNT_LINK_ATTEMPT_ID_REQUIRED = "Account link attempt id is required";
        public static final String SOCIAL_AUTH_PROVIDER_REQUIRED = "Social auth provider must not be null";
        public static final String DELETION_REASONS_REQUIRED = "At least one deletion reason is required";


        private Validation() {
            // Private constructor to prevent instantiation
        }
    }

    private MessageConstants() {
        // Private constructor to prevent instantiation
    }

    public static class File {
        public static final String FILE_NOT_PROVIDED = "FILE_NOT_PROVIDED";
        public static final String FILE_TYPE_NOT_ALLOWED = "FILE_TYPE_NOT_ALLOWED";
        public static final String FILE_SIZE_EXCEEDED = "FILE_SIZE_EXCEEDED";

        private File() {}
    }

    public static class Referrals {
        public static final String SMS_TEMPLATE = "Join me on Dravo! Use my referral code {referralCode} to get bonus rewards. Download the app: {appDownloadUrl}/referralCode={referralCode}";
        public static final String APP_DOWNLOAD_URL = "https://dravo.com";

        private Referrals() {}
    }
}