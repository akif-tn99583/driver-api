package com.technonext.ridesharing.driverservice.security.constants;

import com.technonext.ridesharing.driverservice.constant.ApiRoutes;

import java.util.Arrays;

import static com.technonext.ridesharing.driverservice.constant.ApiRoutes.API_VERSION_V1;

public final class SecurityConstants {

    // Private constructor to prevent instantiation
    private SecurityConstants() {
    }

    // Swagger UI endpoints
    private static final String[] SWAGGER_URLS = {
            "/api-docs/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/swagger-resources/**",
            "/webjars/**"
    };

    // Authentication endpoints - private as requested
    private static final String[] PUBLIC_AUTH_URLS = {
            API_VERSION_V1 + ApiRoutes.AuthController.MOBILE_SEND_OTP,
            API_VERSION_V1 + ApiRoutes.AuthController.EMAIL_SEND_OTP,
            API_VERSION_V1 + ApiRoutes.AuthController.MOBILE_VERIFY_OTP,
            API_VERSION_V1 + ApiRoutes.AuthController.EMAIL_VERIFY_OTP,
            API_VERSION_V1 + ApiRoutes.AuthController.SOCIAL_VERIFY,
            API_VERSION_V1 + ApiRoutes.AuthController.AUTH_ADD_MOBILE,
            API_VERSION_V1 + ApiRoutes.AuthController.WANT_TO_LINK_MOBILE_NUMBER,
            API_VERSION_V1 + ApiRoutes.AuthController.ADD_MOBILE_VERIFY_OTP,
            API_VERSION_V1 + ApiRoutes.AuthController.REFRESH_TOKEN,
            API_VERSION_V1 + ApiRoutes.ConfigController.APP_CONFIG,
            API_VERSION_V1 + ApiRoutes.AuthController.SILENT_LOGIN

    };


    // Public API endpoints - private as requested
    private static final String[] PUBLIC_API_URLS = {
            "/api/public/**"
    };

    private static final String[] ACTUATOR_URLS = {
        "/actuator/**"
    };

    // All public URLs combined - private as requested
    private static final String[] PUBLIC_URLS = combine(
            SWAGGER_URLS,
            ACTUATOR_URLS,
            PUBLIC_AUTH_URLS,
            PUBLIC_API_URLS
    );

    // Helper method to combine string arrays
    private static String[] combine(String[]... arrays) {
        return Arrays.stream(arrays)
                .flatMap(Arrays::stream)
                .toArray(String[]::new);
    }

    // Public method to access the private PUBLIC_URLS
    public static String[] getPublicUrls() {
        return PUBLIC_URLS.clone(); // Return a copy to prevent modification
    }

    // Public method to check if a path is public
    public static boolean isPublicUrl(String path) {
        // Convert ant-style pattern to a simple prefix check
        for (String publicUrl : PUBLIC_URLS) {
            String prefix = publicUrl.replace("/**", "");
            if (path.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }
}