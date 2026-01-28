package com.technonext.ridesharing.driverservice.constant.statusdictionary;

/**
 * StatusCodePrefix constants for services and controllers.
 */
public final class StatusCodePrefix {
    private StatusCodePrefix() {}

    // Service Code
    public static final String DRIVER_SERVICE = "101";
    public static final String GLOBAL_ERROR_SERVICE_PART = "999";

    // Controller Codes
    public static final String GLOBAL_ERROR_CONTROLLER_PART = "000";
    public static final String AUTH_CONTROLLER = "001";
    public static final String ADDRESS_CONTROLLER = "002";
    public static final String CONFIG_CONTROLLER = "003";
    public static final String DRIVER_CONTROLLER = "004";
    public static final String DRIVER_VERIFICATION_CONTROLLER = "005";
    public static final String PAYMENT_CONTROLLER = "006";
    public static final String REGISTRATION_CONTROLLER = "007";
    public static final String PREFERRED_ADDRESS_CONTROLLER = "008";
    public static final String DRIVER_PREFERENCES_CONTROLLER = "009";
    public static final String ACCESS_PERMISSION_CONTROLLER = "010";
    // Add more controller codes as needed
}
