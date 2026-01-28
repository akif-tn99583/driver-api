package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.exception.PendingRegistrationException;
import com.technonext.ridesharing.driverservice.model.dto.request.PendingRegistrationRequestDto;
import com.technonext.ridesharing.driverservice.model.entity.PendingRegistration;
import com.technonext.ridesharing.driverservice.model.enums.PendingRegistrationStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

import java.util.Optional;

public interface PendingRegistrationService {
    PendingRegistration createPendingRegistration(PendingRegistrationRequestDto pendingRegistrationRequestDto);

    Optional<PendingRegistration> findByEmailAndEmailLoginTrue(@NotNull @Email String email);
    Optional<PendingRegistration> findBySocialIdAndSocialAuthProviderAndStatus(String socialId, String socialAuthProvider, PendingRegistrationStatus status);

    PendingRegistration findById(Long pendingRegistrationId) throws PendingRegistrationException;

    PendingRegistration findByPID(String pendingRequestId) throws PendingRegistrationException;

    PendingRegistration updatedByStatus(PendingRegistration pendingRegistration, PendingRegistrationStatus status);
}
