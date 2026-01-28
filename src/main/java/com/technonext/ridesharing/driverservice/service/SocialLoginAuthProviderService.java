package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.model.entity.SocialLoginAuthProvider;

import java.util.List;
import java.util.Optional;

public interface SocialLoginAuthProviderService {
    List<String> getAllProviderNames();

    Optional<SocialLoginAuthProvider> findByProviderNameIgnoreCase(String socialAuthProvider);
}
