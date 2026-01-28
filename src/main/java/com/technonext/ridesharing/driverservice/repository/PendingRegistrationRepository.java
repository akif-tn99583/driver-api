package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.PendingRegistration;
import com.technonext.ridesharing.driverservice.model.enums.PendingRegistrationStatus;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PendingRegistrationRepository extends JpaRepository<PendingRegistration, Long> {
    Optional<PendingRegistration> findByEmailAndEmailLoginTrue(@Param("email") String email);

    Optional<PendingRegistration> findByPid(@Param("pid") String pid);

    Optional<PendingRegistration> findBySocialIdAndSocialAuthProviderAndStatus(@Param("socialId") String socialId,
                                                                               @Param("socialLoginAuthProvider") String socialAuthProvider,
                                                                               @Param("status") PendingRegistrationStatus status);
}
