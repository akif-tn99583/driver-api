package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.constant.statusdictionary.GlobalErrorStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.PendingRegistrationException;
import com.technonext.ridesharing.driverservice.model.dto.request.PendingRegistrationRequestDto;
import com.technonext.ridesharing.driverservice.model.entity.PendingRegistration;
import com.technonext.ridesharing.driverservice.model.enums.PendingRegistrationStatus;
import com.technonext.ridesharing.driverservice.repository.PendingRegistrationRepository;
import com.technonext.ridesharing.driverservice.service.PendingRegistrationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Transactional
@Log4j2
@RequiredArgsConstructor
public class PendingRegistrationServiceImpl implements PendingRegistrationService {

    private final PendingRegistrationRepository repository;

    @Override
    @Transactional
    public PendingRegistration createPendingRegistration(PendingRegistrationRequestDto dto) {
        PendingRegistration entity = mapToEntity(dto);
        return repository.save(entity);
    }

    private PendingRegistration mapToEntity(PendingRegistrationRequestDto dto) {
        return PendingRegistration.builder()
                .socialId(trimToNull(dto.getSocialId()))
                .socialAuthProvider(trimToNull(dto.getSocialAuthProvider()))
                .email(trimToNull(dto.getEmail()))
                .emailLogin(dto.isEmailLogin())
                .status(dto.getStatus())
                .build();
    }

    /**
     * Utility: returns null if string is null or blank, else trimmed.
     */
    private String trimToNull(String value) {
        return (value == null || value.trim().isEmpty()) ? "" : value.trim();
    }

    @Override
    public Optional<PendingRegistration> findByEmailAndEmailLoginTrue(String email) {
        return repository.findByEmailAndEmailLoginTrue(email);
    }

    @Override
    public Optional<PendingRegistration> findBySocialIdAndSocialAuthProviderAndStatus(String socialId, String socialAuthProvider, PendingRegistrationStatus status) {
        return repository.findBySocialIdAndSocialAuthProviderAndStatus(socialId, socialAuthProvider, status);
    }

    @Override
    public PendingRegistration findById(Long pendingRegistrationId) throws PendingRegistrationException {
        log.info("Searching for PendingRegistration with id: {}", pendingRegistrationId);
        try {
            Optional<PendingRegistration> pendingOpt = repository.findById(pendingRegistrationId);

            if (pendingOpt.isPresent()) {
                log.debug("PendingRegistration found with id: {}", pendingRegistrationId);
                return pendingOpt.get();
            } else {
                log.debug("No PendingRegistration found with id: {}", pendingRegistrationId);
                return null; // Or throw an exception if preferred
            }

        } catch (DataAccessException e) {
            throw new PendingRegistrationException(
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getStatusCode()
            );
        } catch (Exception e) {
            throw new PendingRegistrationException(
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getStatusCode()
            );
        }
    }

    @Override
    public PendingRegistration findByPID(String pendingRegistrationId) throws PendingRegistrationException {
        log.info("Searching for PendingRegistration with id: {}", pendingRegistrationId);
        try {
            Optional<PendingRegistration> pendingOpt = repository.findByPid(pendingRegistrationId);

            if (pendingOpt.isPresent()) {
                log.debug("PendingRegistration found with id: {}", pendingRegistrationId);
                return pendingOpt.get();
            } else {
                log.debug("No PendingRegistration found with id: {}", pendingRegistrationId);
                return null; // Or throw an exception if preferred
            }

        } catch (DataAccessException e) {
            throw new PendingRegistrationException(
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getStatusCode()
            );
        } catch (Exception e) {
            throw new PendingRegistrationException(
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getStatusCode()
            );
        }
    }

    @Override
    @Transactional
    public PendingRegistration updatedByStatus(PendingRegistration pendingRegistration, PendingRegistrationStatus status) {
        pendingRegistration.setStatus(status);
        return repository.save(pendingRegistration);
    }

}