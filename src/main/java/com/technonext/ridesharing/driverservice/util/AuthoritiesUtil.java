package com.technonext.ridesharing.driverservice.util;

import com.technonext.ridesharing.driverservice.security.constants.AuthorityConstants;

import java.util.ArrayList;
import java.util.List;

public class AuthoritiesUtil {

    private AuthoritiesUtil() {
        // Utility class — prevent instantiation
    }

    /**
     * Returns authorities based on user type.
     */
    public static List<String> getAuthorities(String userType) {
        List<String> authorities = new ArrayList<>();

        if (userType != null) {
            authorities.add(AuthorityConstants.ROLE_DRIVER);
        }

        return authorities;
    }
}
