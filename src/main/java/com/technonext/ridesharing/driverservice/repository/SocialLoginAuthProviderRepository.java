package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.SocialLoginAuthProvider;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SocialLoginAuthProviderRepository extends JpaRepository<SocialLoginAuthProvider, Long> {
    @Query("SELECT p.providerName FROM SocialLoginAuthProvider p")
    List<String> findAllProviderNames();

    Optional<SocialLoginAuthProvider> findByProviderNameEqualsIgnoreCase(@Param("providerName") String providerName);

}
