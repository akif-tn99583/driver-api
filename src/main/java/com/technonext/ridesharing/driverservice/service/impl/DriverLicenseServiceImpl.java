package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.filemanager.service.FileManagerService;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.DriverStatusDictionary;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.DriverVerificationStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.exception.DriverLicenseException;
import com.technonext.ridesharing.driverservice.model.dto.internal.DriverLicenseDTO;
import com.technonext.ridesharing.driverservice.model.dto.request.LicenseVerificationRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverLicenseResponse;
import com.technonext.ridesharing.driverservice.model.entity.Driver;
import com.technonext.ridesharing.driverservice.model.entity.DriverLicense;
import com.technonext.ridesharing.driverservice.model.mapper.DriverLicenseMapper;
import com.technonext.ridesharing.driverservice.repository.DriverLicenseRepository;
import com.technonext.ridesharing.driverservice.repository.DriverRepository;
import com.technonext.ridesharing.driverservice.service.DriverLicenseService;
import com.technonext.ridesharing.driverservice.service.IdGeneratorService;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotBlank;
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

@Service
@Transactional
@RequiredArgsConstructor
@Log4j2
public class DriverLicenseServiceImpl implements DriverLicenseService {

    private final IdGeneratorService idGeneratorService;

    private final DriverLicenseRepository driverLicenseRepository;
    private final DriverLicenseMapper driverLicenseMapper;
    private final DriverRepository driverRepository;
    private final FileManagerService fileManagerService;

    @Override
    public DriverLicenseDTO createDriverLicense(DriverLicenseDTO driverLicenseDTO) {
        DriverLicense driverLicense = driverLicenseMapper.convertToEntity(driverLicenseDTO);
        return driverLicenseMapper.convertToDto(driverLicenseRepository.save(driverLicense));
    }

    @Override
    public Optional<DriverLicenseDTO> getDriverLicenseByDriverId(@NotBlank String driverId) {
        return driverLicenseRepository.findByDriverId(driverId)
                .map(driverLicenseMapper::convertToDto);
    }

    @Override
    public DriverLicenseDTO updateDriverLicense(DriverLicenseDTO driverLicenseDTO) throws DriverLicenseException {
        log.debug("Updating driver license: {} for driver: {}", driverLicenseDTO.getLicenseId(), driverLicenseDTO.getDriverId());
        try {
            Optional<DriverLicense> existingEntity = driverLicenseRepository.findByDriverId(driverLicenseDTO.getDriverId());
            if (existingEntity.isEmpty()) {
                throw new DriverLicenseException(
                        DriverVerificationStatusDictionary.DRIVER_LICENSE_NOT_EXIST.getMessage(),
                        DriverVerificationStatusDictionary.DRIVER_LICENSE_NOT_EXIST.getStatusCode()
                );
            }

            DriverLicense entityToUpdate = updateDriverLicenseEntity(driverLicenseDTO, existingEntity.get());

            // Save the updated entity
            DriverLicense savedEntity = driverLicenseRepository.save(entityToUpdate);

            log.info("Successfully updated driver license: {} for driver: {}",
                    driverLicenseDTO.getLicenseId(), driverLicenseDTO.getDriverId());

            return driverLicenseMapper.convertToDto(savedEntity);

        } catch (Exception e) {
            log.error("Error updating driver license: {}", e.getMessage());
            throw new DriverLicenseException(
                    DriverVerificationStatusDictionary.DRIVER_LICENSE_UPDATE_FAILED.getMessage(),
                    DriverVerificationStatusDictionary.DRIVER_LICENSE_UPDATE_FAILED.getStatusCode()
            );
        }
    }

    @Override
    public DriverLicenseResponse getDriverLicenses(String driverId) throws DriverException, DriverLicenseException {
        String agentId = SecurityContextHolder.getContext().getAuthentication().getName();
        boolean locked = lockDriverForViewing(driverId, agentId);

        if (!locked) {
            throw new DriverLicenseException(
                    DriverVerificationStatusDictionary.LOCK_ACQUIRED.getMessage(),
                    DriverVerificationStatusDictionary.LOCK_ACQUIRED.getStatusCode()
            );
        }
        Driver driver = driverRepository.findByPid(driverId)
                .orElseThrow(() -> new DriverException(
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                ));

        List<DriverLicense> licenses = driverLicenseRepository.findAllByDriverIdOrderByVersionDesc(driverId);

        if (licenses.isEmpty()) {
            throw new DriverLicenseException(
                    DriverVerificationStatusDictionary.DRIVER_LICENSE_NOT_EXIST.getMessage(),
                    DriverVerificationStatusDictionary.DRIVER_LICENSE_NOT_EXIST.getStatusCode()
            );
        }

        List<DriverLicenseDTO> licenseDTOs = licenses.stream()
                .map(license -> {
                    DriverLicenseDTO dto = driverLicenseMapper.convertToDto(license);

                    try {
                        if (license.getLicenseFrontPath() != null)
                            dto.setLicenseFrontPath(fileManagerService.downloadLinkGenerate(license.getLicenseFrontPath(), 120L));
                        if (license.getLicenseBackPath() != null)
                            dto.setLicenseBackPath(fileManagerService.downloadLinkGenerate(license.getLicenseBackPath(), 120L));
                    } catch (IOException ioException) {
                        dto.setLicenseFrontPath(null);
                        dto.setLicenseBackPath(null); // fallback
                    }

                    return dto;
                })
                .toList();

        DriverLicenseDTO current = licenseDTOs.getFirst();
        List<DriverLicenseDTO> previous = licenseDTOs.size() > 1
                ? licenseDTOs.subList(1, licenseDTOs.size())
                : Collections.emptyList();

        return DriverLicenseResponse.builder()
                .name(driver.getFullName())
                .currentLicense(current)
                .previousLicenses(previous)
                .build();
    }

    @Override
    public void verifyLicense(LicenseVerificationRequest request) throws DriverException {
        DriverLicense latestLicense = driverLicenseRepository
                .findFirstByDriverIdOrderByVersionDesc(request.getDriverId())
                .orElseThrow(() -> new DriverException(
                        DriverVerificationStatusDictionary.DRIVER_LICENSE_NOT_EXIST.getMessage(),
                        DriverVerificationStatusDictionary.DRIVER_LICENSE_NOT_EXIST.getStatusCode()
                ));

        if (!latestLicense.getPid().equals(request.getLicenseId())) {
            throw new DriverException(
                    DriverVerificationStatusDictionary.ONLY_LATEST_VERSION_CAN_BE_VERIFIED.getMessage(),
                    DriverVerificationStatusDictionary.ONLY_LATEST_VERSION_CAN_BE_VERIFIED.getStatusCode()
            );
        }

        latestLicense.setVerificationStatus(request.getStatus());
        latestLicense.setVerificationNotes(request.getVerificationNotes());

        String agentId = SecurityContextHolder.getContext().getAuthentication().getName();
        if (agentId.equals(latestLicense.getAssignee())) {
            latestLicense.setAssignee(null);
            latestLicense.setExpireAt(null);
        }

        driverLicenseRepository.save(latestLicense);
    }

    @Override
    public Integer getNextVersionForDriverLicense(String driverId) {
        return driverLicenseRepository.findMaxVersionByDriverId(driverId).orElse(0) + 1;
    }

    private DriverLicense updateDriverLicenseEntity(DriverLicenseDTO driverLicenseDTO, DriverLicense existingEntity) {
        // Update only the fields that can be changed
        existingEntity.setLicenseNumber(driverLicenseDTO.getLicenseNumber());
        existingEntity.setLicenseType(driverLicenseDTO.getLicenseType());
        existingEntity.setExpiryDate(driverLicenseDTO.getExpiryDate());
        existingEntity.setIssueDate(driverLicenseDTO.getIssueDate());
        existingEntity.setIssuingAuthority(driverLicenseDTO.getIssuingAuthority());
        existingEntity.setLicenseFrontPath(driverLicenseDTO.getLicenseFrontPath());
        existingEntity.setLicenseBackPath(driverLicenseDTO.getLicenseBackPath());
        existingEntity.setVerificationStatus(driverLicenseDTO.getVerificationStatus());
        existingEntity.setVerificationNotes(driverLicenseDTO.getVerificationNotes());

        return existingEntity;
    }

    @Transactional
    public boolean lockDriverForViewing(String driverId, String agentId) throws DriverLicenseException {
        DriverLicense driverLicense = driverLicenseRepository
                .findFirstByDriverIdOrderByVersionDesc(driverId)
                .orElseThrow(() -> new DriverLicenseException(
                        DriverVerificationStatusDictionary.DRIVER_LICENSE_NOT_EXIST.getMessage(),
                        DriverVerificationStatusDictionary.DRIVER_LICENSE_NOT_EXIST.getStatusCode()
                ));

        // Check if locked by someone else and not expired
        if (driverLicense.getAssignee() != null && !driverLicense.getAssignee().equals(agentId) &&
                driverLicense.getExpireAt() != null && driverLicense.getExpireAt().isAfter(Instant.now())) {
            return false; // Already locked
        }

        // Assign lock
        driverLicense.setAssignee(agentId);
        driverLicense.setExpireAt(Instant.now().plus(2, ChronoUnit.MINUTES)); // lock expires after 2 mins
        driverLicenseRepository.save(driverLicense);

        return true;
    }
}