package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.model.entity.SocialLoginAuthProvider;
import com.technonext.ridesharing.driverservice.repository.SocialLoginAuthProviderRepository;
import com.technonext.ridesharing.driverservice.service.SocialLoginAuthProviderService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class SocialLoginAuthProviderServiceImpl implements SocialLoginAuthProviderService {

    private  final SocialLoginAuthProviderRepository socialLoginAuthProviderRepository;

    @Override
    public List<String> getAllProviderNames() {
        return socialLoginAuthProviderRepository.findAllProviderNames();
    }

    @Override
    public Optional<SocialLoginAuthProvider> findByProviderNameIgnoreCase(String name) {
        return socialLoginAuthProviderRepository.findByProviderNameEqualsIgnoreCase(name);
    }
}
