package com.technonext.ridesharing.driverservice.constant;

public final class ApiRoutes {
    private ApiRoutes() {}

    public static final String API_VERSION_V1 = "/api/v1";

    /**
     * Driver Authentication Controller Routes
     */
    public static final class AuthController {

        private AuthController() {}

        /**
         * @method POST
         * @description submit mobile no to send OTP
         */
        public static final String MOBILE_SEND_OTP = "/auth/mobile/send-otp";

        /**
         * @method POST
         * @description submit email no to send OTP
         */
        public static final String EMAIL_SEND_OTP = "/auth/email/send-otp";

        /**
         * @method POST
         * @description submit OTP and mobile to verify and authenticate a driver
         */
        public static final String MOBILE_VERIFY_OTP = "/auth/mobile/verify-otp";

        /**
         * @method POST
         * @description submit OTP and mobile to verify and authenticate a driver
         */
        public static final String ADD_MOBILE_VERIFY_OTP = "/auth/add-mobile/verify-otp";

        /**
         * @method POST
         * @description submit OTP and email to verify and authenticate a driver
         */
        public static final String EMAIL_VERIFY_OTP = "/auth/email/verify-otp";


        /**
         * @method POST
         * @description Required to add mobile number and save diver for login
         */
        public static final String AUTH_ADD_MOBILE = "/auth/add-mobile";

        /**
         * @method POST
         * @description Required to add mobile number and save diver for login
         */
        public static final String WANT_TO_LINK_MOBILE_NUMBER = "/auth/want-to-link";


        /**
         * @method POST
         * @description submit id_token from firebase to verify social user
         */
        public static final String SOCIAL_VERIFY = "/auth/social/verify";

        /**
         * @method POST
         * @description submit mobile no to add mobile to linked account
         */
        public static final String SOCIAL_ADD_MOBILE = "/auth/social/mobile/add";

        /**
         * @method POST
         * @description verify OTP of the mobile of linked account
         */
        public static final String SOCIAL_VERIFY_MOBILE = "/auth/social/mobile/verify";

        /**
         * @method POST
         * @description Refresh JWT access token using a valid refresh token
         */
        public static final String REFRESH_TOKEN = "/auth/refresh";

        /**
         * @method POST
         * @description Logout user by invalidating session and tokens
         */
        public static final String LOGOUT = "/auth/logout";

        /**
         * @method POST
         * @description Perform silent login when the refresh token expires.
         *              Validates session and issues a new access token without requiring full login.
         */
        public static final String SILENT_LOGIN = "/auth/silent-login";

    }

    /**
     * Driver Registration Controller Routes
     */
    public static final class RegistrationController {
        private RegistrationController() {}

        /**
         * @method POST GET
         * @description start driver registration
         */
        public static final String START = "/registration/start";

        /**
         * @method POST
         * @description upload driver's profile picture in registration process
         */
        public static final String PROFILE_PICTURE = "/registration/profile-picture";

        /**
         * @method POST
         * @description post driver identity documents and personal info
         */
        public static final String IDENTITY = "/registration/identity";

        /**
         * @method POST
         * @description submit driver documents eg. Driving license, delivery slips
         */
        public static final String DOCUMENTS = "/registration/documents";

        /**
         * @method POST
         * @description submit registration related additional info like guardian nid or others
         */
        public static final String ADDITIONAL_INFO = "/registration/additional-info";

        /**
         * @method POST
         * @description submit payment related options for drivers
         */
        public static final String PAYOUT_DESTINATION = "/registration/payout-destination";

        /**
         * @method PATCH
         * @description update registration step when mobile thinks it's complete
         */
        public static final String STEP_UPDATE_BY_STEP_ORDER = "/registration/steps/{stepOrder}";
    }

    /**
     * Driver Service Controller Routes
     */
    public static final class DriverController {
        private DriverController() {}

        /**
         * @method POST, GET
         * @description upload and get profile picture of a driver (id should be got from security context)
         */
        public static final String PROFILE_PICTURE = "/drivers/profile-picture";

        /**
         * @method GET
         * @description Get driver profile
         */
        public static final String PROFILE = "/drivers/profile";

        /**
         * @method GET
         * @description Get driver details for authenticated driver
         */
        public static final String DRIVER_DETAILS = "/drivers/details";

        /**
         * @method GET
         * @description Get driver profile
         */
        public static final String DRIVER_ACCOUNT_STATUS = "/drivers/account/status";

        /**
         * @method GET
         * @description Check deletion conditions (ongoing rides, scheduled rides)
         */
        public static final String DELETE_CONDITION_CHECK = "/drivers/account/delete-request/check-conditions";

        /**
         * @method GET
         * @description Get deletion reason questions
         */
        public static final String DELETE_REQUEST_QUESTIONS = "/drivers/account/delete-request/questions";

        /**
         * @method POST
         * @description Request driver account deletion
         */
        public static final String DELETE_REQUEST = "/drivers/account/delete-request";

        /**
         * @method GET
         * @description Get driver profile
         */
        public static final String PROFILE_BY_ID = "/drivers/{driverId}";

        /**
         * @method GET
         * @description Get driver identity
         */
        public static final String DRIVER_IDENTITY = "/drivers/identity/{driverId}";

        /**
         * @method GET
         * @description Get driver license
         */
        public static final String DRIVER_LICENSE = "/drivers/license/{driverId}";

        /**
         * @method GET
         * @description Get driver additional info
         */
        public static final String DRIVER_ADDITIONAL_INFO = "/drivers/additional-info/{driverId}";

        /**
         * @method POST
         * @description Get list of driver details by driver IDs
         */
        public static final String DRIVER_DETAILS_LIST = "/drivers/details";

        /**
         * @method POST
         * @description Get list of drivers
         */
        public static final String DRIVERS = "/drivers";

        /**
         * @method POST
         * @description Get list of drivers with paginated list
         */
        public static final String DRIVER_FILTER = "/drivers/filter";

        /**
         * @method POST
         * @description Connect social account for a driver (driverId should be retrieved from security context)
         */
        public static final String CONNECT_SOCIAL_ACCOUNT = "/drivers/social/connect";

        /**
         * @method POST
         * @description Disconnect social account for a driver (driverId should be retrieved from security context)
         */
        public static final String DISCONNECT_SOCIAL_ACCOUNT = "/drivers/social/disconnect";
    }

    public static final class DriverAccountDeletionController {
        /**
         * @method GET
         * @description Check deletion conditions (ongoing trips, scheduled trips) for driver
         */
        public static final String DELETION_ELIGIBILITY = "/drivers/account/deletion/eligibility";

        /**
         * @method GET
         * @description Get deletion reasons for driver
         */
        public static final String DELETION_REASONS = "/drivers/account/deletion/reasons";
    }




    /**
     * Payment Service Controller Routes
     */
    public static final class PaymentController {
        private PaymentController() {}

        /**
         * @method GET
         * @description get payment list for a country
         */
        public static final String PAYMENT_METHODS_BY_COUNTRY = "/payments/methods";

        /**
         * @method GET
         * @description Get institution list (Basically BANK list in the country)
         */
        public static final String INSTITUTIONS_BY_COUNTRY = "/payments/institutions";

        /**
         * @method GET
         * @description Get regions by country (District list)
         */
        public static final String REGIONS_BY_COUNTRY = "/payments/regions";

        /**
         * @method GET
         * @description Get Branch list by institution and district/region
         */
        public static final String INSTITUTIONS_BRANCH_BY_COUNTRY = "/payments/institutions/branches";
    }

    /**
     * Driver App Config Controller Routes
     */
    public static final class ConfigController {
        private ConfigController() {}

        /**
         * @method GET
         * @description Get app config data
         */
        public static final String APP_CONFIG = "/drivers/app-config";
    }

    /**
     * Driver Service Controller Routes
     */
    public static final class DriverVerificationController {
        private DriverVerificationController() {}

        /**
         * @method PATCH
         * @description Verify driver identity
         */

        public static final String VERIFY_DRIVER_IDENTITY = "/registration/identity/verify";

        /**
         * @method PATCH
         * @description Verify driver license
         */
        public static final String VERIFY_DRIVER_LICENSE = "/registration/documents/verify";

        /**
         * @method PATCH
         * @description Verify driver additional-info
         */
        public static final String VERIFY_DRIVER_ADDITIONAL_IDENTITY = "/registration/additional-info/verify";

        /**
         * @method POST
         * @description Verify driver final verification
         */
        public static final String DRIVER_FINAL_VERIFICATION = "/registration/final-verification";

        /**
         * @method GET
         * @description Get list of questionnaire for final verification
         */
        public static final String VERIFICATION_QUESTIONNAIRE = "/registration/verification/questionnaire";
    }

    /**
     * Preferred Address Controller Routes
     */
    public static final class PreferredAddressController {
        private PreferredAddressController() {}

        /**
         * @method POST
         * @description Set driver preferred address (driverId from JWT token)
         */
        public static final String SET_DRIVER_PREFERRED_ADDRESS = "/drivers/preferred-address";

        /**
         * @method POST
         * @description Reset driver preferred address (driverId from JWT token)
         */
        public static final String RESET_DRIVER_PREFERRED_ADDRESS = "/drivers/preferred-address/reset";

        /**
         * @method GET
         * @description Get driver preferred address (driverId from JWT token)
         */
        public static final String GET_DRIVER_PREFERRED_ADDRESS = "/drivers/preferred-address";
    }

    /**
     * Address Controller Routes
     */
    public static final class AddressController {
        private AddressController() {}

        /**
         * @method GET, POST or PUT
         * @description get driver-saved addresses
         */
        public static final String ADDRESSES = "/drivers/addresses";

        /**
         * @method GET, PUT, DELETE
         * @description get, update, or delete driver address by ID
         */
        public static final String ADDRESSES_BY_ID = "/drivers/addresses/{addressId}";
    }

    /**
     * Driver Preferences Controller Routes
     */
    public static final class PreferencesController {
        private PreferencesController() {
        }

        /**
         * @method GET, PUT
         * @description Get/Update driver preferences by service type (driverId from JWT token)
         */
        public static final String DRIVER_PREFERENCES = "/drivers/preferences";

    }

    /**
     * Referral Controller Routes
     */
    public static final class ReferralController {
        private ReferralController() {}

        /**
         * @method GET
         * @description Get referral summary for authenticated referrer
         */
        public static final String SUMMARY = "/referrals/summary";

        /**
         * @method POST
         * @description Generate deep link and prefilled SMS body for sharing referral code
         */
        public static final String SHARE_SMS_LINK = "/referrals/share/sms-link";
    }

    public static final class DevicePermissionController {

        private DevicePermissionController() {
        }
        /**
         * @method GET, POST
         * @description store user access permission
         */
        public static final String DEVICE_PERMISSION = "/drivers/device-permissions";
    }
}