package com.technonext.ridesharing.driverservice.model.enums;

import lombok.Getter;

@Getter
public enum SocialAuthProvider {
    FACEBOOK("facebook.com"),
    GOOGLE("google.com"),
    APPLE("apple.com");

    private final String providerName;

    SocialAuthProvider(String providerName) {
        this.providerName = providerName;
    }
}
