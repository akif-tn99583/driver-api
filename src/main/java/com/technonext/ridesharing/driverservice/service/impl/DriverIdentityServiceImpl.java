package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.filemanager.service.FileManagerService;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.DriverStatusDictionary;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.DriverVerificationStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.exception.DriverIdentityException;
import com.technonext.ridesharing.driverservice.model.dto.internal.DriverAdditionalIdentityDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.DriverIdentityDTO;
import com.technonext.ridesharing.driverservice.model.dto.request.IdentityVerificationRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverAdditionalIdentityResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverIdentityResponse;
import com.technonext.ridesharing.driverservice.model.entity.Driver;
import com.technonext.ridesharing.driverservice.model.entity.DriverAdditionalIdentity;
import com.technonext.ridesharing.driverservice.model.entity.DriverIdentity;
import com.technonext.ridesharing.driverservice.model.mapper.DriverIdentityMapper;
import com.technonext.ridesharing.driverservice.repository.DriverAdditionalIdentityRepository;
import com.technonext.ridesharing.driverservice.repository.DriverIdentityRepository;
import com.technonext.ridesharing.driverservice.repository.DriverRepository;
import com.technonext.ridesharing.driverservice.service.DriverIdentityService;
import com.technonext.ridesharing.driverservice.service.IdGeneratorService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Log4j2
public class DriverIdentityServiceImpl implements DriverIdentityService {

    private final DriverRepository driverRepository;
    private final DriverIdentityRepository driverIdentityRepository;
    private final DriverAdditionalIdentityRepository driverAdditionalIdentityRepository;

    private final IdGeneratorService idGeneratorService;

    private final DriverIdentityMapper driverIdentityMapper;

    private final FileManagerService fileManagerService;

    @Override
    public DriverIdentityDTO createDriverIdentity(DriverIdentityDTO driverIdentityDTO) {
        DriverIdentity driverIdentity = driverIdentityMapper.convertToEntity(driverIdentityDTO);
        return driverIdentityMapper.convertToDto(driverIdentityRepository.save(driverIdentity));
    }

    @Override
    public DriverAdditionalIdentityDTO createDriverAdditionalIdentity(DriverAdditionalIdentityDTO driverAdditionalIdentityDTO) {
        DriverAdditionalIdentity driverAdditionalIdentity = driverIdentityMapper.convertToEntity(driverAdditionalIdentityDTO);
        return driverIdentityMapper.convertToDto(driverAdditionalIdentityRepository.save(driverAdditionalIdentity));
    }

    @Override
    public Optional<DriverIdentityDTO> getDriverIdentityByDriverId(String driverId) {
        return driverIdentityRepository.findByDriverId(driverId)
                .map(driverIdentityMapper::convertToDto);
    }

    @Override
    public Optional<DriverAdditionalIdentityDTO> getDriverAdditionalIdentityByDriverId(String driverId) {
        return driverAdditionalIdentityRepository.findIdentityByDriverId(driverId)
                .map(driverIdentityMapper::convertToDto);
    }

    @Override
    public DriverIdentityResponse getDriverIdentities(String driverId) throws DriverException, DriverIdentityException {
        String agentId = SecurityContextHolder.getContext().getAuthentication().getName();
        boolean locked = lockDriverForViewing(driverId, agentId);

        if (!locked) {
            throw new DriverIdentityException(
                    DriverVerificationStatusDictionary.LOCK_ACQUIRED.getMessage(),
                    DriverVerificationStatusDictionary.LOCK_ACQUIRED.getStatusCode()
            );
        }

        Driver driver = driverRepository.findByPid(driverId)
                .orElseThrow(() -> new DriverException(
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                ));

        List<DriverIdentity> identities = driverIdentityRepository
                .findAllByDriverIdOrderByVersionDesc(driverId);
        if (identities.isEmpty()) {
            throw new DriverIdentityException(
                    DriverVerificationStatusDictionary.IDENTITIES_NOT_FOUND.getMessage(),
                    DriverVerificationStatusDictionary.IDENTITIES_NOT_FOUND.getStatusCode()
            );
        }
        List<DriverIdentityDTO> identityDTOs = identities.stream()
                .map(identity -> {
                    DriverIdentityDTO dto = driverIdentityMapper.convertToDto(identity);

                    // Generate signed download links for front and back images
                    try {
                        if (identity.getIdentityFrontPath() != null)
                            dto.setIdentityFrontPath(fileManagerService.downloadLinkGenerate(identity.getIdentityFrontPath(), 120L));
                        if (identity.getIdentityBackPath() != null)
                            dto.setIdentityBackPath(fileManagerService.downloadLinkGenerate(identity.getIdentityBackPath(), 120L));
                    } catch (IOException ioException) {
                        log.error("Failed to generate download link for driver identity [{}] version [{}]", dto.getIdentityId(), dto.getVersion(), ioException);
                        dto.setIdentityFrontPath(null);
                        dto.setIdentityBackPath(null);
                    }

                    return dto;
                })
                .toList();

        DriverIdentityDTO current = identityDTOs.getFirst(); // latest version
        List<DriverIdentityDTO> previous = identityDTOs.size() > 1
                ? identityDTOs.subList(1, identityDTOs.size())
                : Collections.emptyList();

        return DriverIdentityResponse.builder()
                .name(driver.getFullName())
                .currentIdentity(current)
                .previousIdentities(previous)
                .build();
    }

    @Override
    public DriverAdditionalIdentityResponse getDriverAdditionalIdentities(String driverId) throws DriverException, DriverIdentityException {
        String agentId = SecurityContextHolder.getContext().getAuthentication().getName();
        boolean locked = lockDriverForViewing(driverId, agentId);

        if (!locked) {
            throw new DriverIdentityException(
                    DriverVerificationStatusDictionary.LOCK_ACQUIRED.getMessage(),
                    DriverVerificationStatusDictionary.LOCK_ACQUIRED.getStatusCode()
            );
        }
        // Validate driver existence
        Driver driver = driverRepository.findByPid(driverId)
                .orElseThrow(() -> new DriverException(
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                ));

        // Fetch all identities sorted by version (latest first)
        List<DriverAdditionalIdentity> identities =
                driverAdditionalIdentityRepository.findAllByDriverIdOrderByVersionDesc(driverId);

        if (identities.isEmpty()) {
            throw new DriverIdentityException(
                    DriverVerificationStatusDictionary.ADDITIONAL_IDENTITY_NOT_FOUND.getMessage(),
                    DriverVerificationStatusDictionary.ADDITIONAL_IDENTITY_NOT_FOUND.getStatusCode()
            );
        }

        // Map entities to DTOs and generate download links
        List<DriverAdditionalIdentityDTO> identityDTOs = identities.stream()
                .map(identity -> {
                    DriverAdditionalIdentityDTO dto = driverIdentityMapper.convertToDto(identity);
                    // Generate signed download links for front and back images
                    try {
                        if (identity.getIdentityFrontPath() != null)
                            dto.setIdentityFrontPath(fileManagerService.downloadLinkGenerate(identity.getIdentityFrontPath(), 120L));
                        if (identity.getIdentityBackPath() != null)
                            dto.setIdentityBackPath(fileManagerService.downloadLinkGenerate(identity.getIdentityBackPath(), 120L));
                    } catch (IOException ioException) {
                        log.error("Failed to generate download link for driver identity [{}] version [{}]", dto.getIdentityId(), dto.getVersion(), ioException);
                        dto.setIdentityFrontPath(null);
                        dto.setIdentityBackPath(null);
                    }
                    return dto;
                })
                .collect(Collectors.toList());

        // Split into current and previous
        DriverAdditionalIdentityDTO current = identityDTOs.getFirst();
        List<DriverAdditionalIdentityDTO> previous =
                identityDTOs.size() > 1 ? identityDTOs.subList(1, identityDTOs.size()) : Collections.emptyList();

        // Build response
        return DriverAdditionalIdentityResponse.builder()
                .name(driver.getFullName())
                .currentAdditionalInfo(current)
                .previousAdditionalInfos(previous)
                .build();
    }

    @Override
    public void verifyIdentity(IdentityVerificationRequest request) throws DriverException {
        DriverIdentity latestIdentity = driverIdentityRepository
                .findFirstByDriverIdOrderByVersionDesc(request.getDriverId())
                .orElseThrow(() -> new DriverException(
                        DriverVerificationStatusDictionary.IDENTITIES_NOT_FOUND.getMessage(),
                        DriverVerificationStatusDictionary.IDENTITIES_NOT_FOUND.getStatusCode()
                ));

        if (!latestIdentity.getPid().equals(request.getIdentityId())) {
            throw new DriverException(
                    DriverVerificationStatusDictionary.ONLY_LATEST_VERSION_CAN_BE_VERIFIED.getMessage(),
                    DriverVerificationStatusDictionary.ONLY_LATEST_VERSION_CAN_BE_VERIFIED.getStatusCode()
            );
        }

        latestIdentity.setVerificationStatus(request.getStatus());
        latestIdentity.setVerificationNotes(request.getVerificationNotes());

        String agentId = SecurityContextHolder.getContext().getAuthentication().getName();
        if (agentId.equals(latestIdentity.getAssignee())) {
            latestIdentity.setAssignee(null);
            latestIdentity.setExpireAt(null);
        }

        driverIdentityRepository.save(latestIdentity);
    }

    @Override
    public void verifyAdditionalIdentity(IdentityVerificationRequest request) throws DriverException {
        DriverAdditionalIdentity latestAdditionalIdentity = driverAdditionalIdentityRepository
                .findFirstByDriverIdOrderByVersionDesc(request.getDriverId())
                .orElseThrow(() -> new DriverException(
                        DriverVerificationStatusDictionary.ADDITIONAL_IDENTITY_NOT_FOUND.getMessage(),
                        DriverVerificationStatusDictionary.ADDITIONAL_IDENTITY_NOT_FOUND.getStatusCode()
                ));

        if (!latestAdditionalIdentity.getPid().equals(request.getIdentityId())) {
            throw new DriverException(
                    DriverVerificationStatusDictionary.ONLY_LATEST_VERSION_CAN_BE_VERIFIED.getMessage(),
                    DriverVerificationStatusDictionary.ONLY_LATEST_VERSION_CAN_BE_VERIFIED.getStatusCode()
            );
        }

        latestAdditionalIdentity.setVerificationStatus(request.getStatus());
        latestAdditionalIdentity.setVerificationNotes(request.getVerificationNotes());

        String agentId = SecurityContextHolder.getContext().getAuthentication().getName();
        if (agentId.equals(latestAdditionalIdentity.getAssignee())) {
            latestAdditionalIdentity.setAssignee(null);
            latestAdditionalIdentity.setExpireAt(null);
        }

        driverAdditionalIdentityRepository.save(latestAdditionalIdentity);
    }


    @Override
    public Integer getNextVersionForDriver(String driverId) {
        return driverIdentityRepository.findMaxVersionByDriverId(driverId).orElse(0) + 1;
    }

    @Override
    public Integer getNextVersionForAdditionalIdentity(String driverId) {
        return driverAdditionalIdentityRepository.findMaxVersionByDriverId(driverId).orElse(0) + 1;
    }

    @Transactional
    public boolean lockDriverForViewing(String driverId, String agentId) throws DriverIdentityException {
        DriverIdentity identity = driverIdentityRepository
                .findFirstByDriverIdOrderByVersionDesc(driverId)
                .orElseThrow(() -> new DriverIdentityException(
                        DriverVerificationStatusDictionary.IDENTITIES_NOT_FOUND.getMessage(),
                        DriverVerificationStatusDictionary.IDENTITIES_NOT_FOUND.getStatusCode()
                ));

        // Check if locked by someone else and not expired
        if (identity.getAssignee() != null && !identity.getAssignee().equals(agentId) &&
                identity.getExpireAt() != null && identity.getExpireAt().isAfter(Instant.now())) {
            return false; // Already locked
        }

        // Assign lock
        identity.setAssignee(agentId);
        identity.setExpireAt(Instant.now().plus(2, ChronoUnit.MINUTES)); // lock expires after 2 mins
        driverIdentityRepository.save(identity);

        return true;
    }

    @Transactional
    public void releaseLock(DriverIdentity latestIdentity, String agentId) {
        if (agentId.equals(latestIdentity.getAssignee())) {
            latestIdentity.setAssignee(null);
            latestIdentity.setExpireAt(null);
            driverIdentityRepository.save(latestIdentity);
        }
    }
}