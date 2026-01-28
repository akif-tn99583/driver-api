package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.constant.statusdictionary.DriverStatusDictionary;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.DriverVerificationStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.exception.DriverIdentityException;
import com.technonext.ridesharing.driverservice.exception.DriverLicenseException;
import com.technonext.ridesharing.driverservice.model.dto.request.FinalVerificationRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.QuestionnaireAnswerResponse;
import com.technonext.ridesharing.driverservice.model.entity.*;
import com.technonext.ridesharing.driverservice.model.enums.RegistrationStatus;
import com.technonext.ridesharing.driverservice.model.enums.ServiceType;
import com.technonext.ridesharing.driverservice.model.enums.VerificationStatus;
import com.technonext.ridesharing.driverservice.repository.*;
import com.technonext.ridesharing.driverservice.service.DriverVerificationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Log4j2
public class DriverVerificationServiceImpl implements DriverVerificationService {

    private final DriverRepository driverRepository;
    private final DriverIdentityRepository driverIdentityRepository;
    private final DriverLicenseRepository driverLicenseRepository;
    private final DriverAdditionalIdentityRepository driverAdditionalIdentityRepository;
    private final DriverVerificationAuditRepository auditRepository;
    private final DriverVerificationHistoryRepository driverVerificationHistoryRepository;

    @Transactional
    public void finalVerifyDriver(FinalVerificationRequest request) throws DriverException, DriverIdentityException, DriverLicenseException {

        log.info("Driver id for finalVerifyDriver : {}", request.getDriverId());

        Driver driver = driverRepository.findByPid(request.getDriverId())
                .orElseThrow(() -> new DriverException(
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                ));

        ServiceType serviceType = ServiceType.fromName(driver.getServiceTypeName());

        // Identity check (always required)
        DriverIdentity identity = driverIdentityRepository.findFirstByDriverIdOrderByVersionDesc(request.getDriverId())
                .orElseThrow(() -> new DriverIdentityException(
                        DriverVerificationStatusDictionary.IDENTITIES_NOT_FOUND.getMessage(),
                        DriverVerificationStatusDictionary.IDENTITIES_NOT_FOUND.getStatusCode()
                ));

        // ✅ Identity always required
        if (identity.getVerificationStatus() != VerificationStatus.VERIFIED) {
            throw new DriverException(
                    DriverVerificationStatusDictionary.ALL_DOCS_MUST_BE_VERIFIED.getMessage(),
                    DriverVerificationStatusDictionary.ALL_DOCS_MUST_BE_VERIFIED.getStatusCode()
            );
        }

        // License check (only if required)
        if (serviceType.requiresLicense()) {
            DriverLicense license = driverLicenseRepository.findFirstByDriverIdOrderByVersionDesc(request.getDriverId())
                    .orElseThrow(() -> new DriverLicenseException(
                            DriverVerificationStatusDictionary.DRIVER_LICENSE_NOT_EXIST.getMessage(),
                            DriverVerificationStatusDictionary.DRIVER_LICENSE_NOT_EXIST.getStatusCode()
                    ));

            if (license.getVerificationStatus() != VerificationStatus.VERIFIED) {
                throw new DriverException(
                        DriverVerificationStatusDictionary.ALL_DOCS_MUST_BE_VERIFIED.getMessage(),
                        DriverVerificationStatusDictionary.ALL_DOCS_MUST_BE_VERIFIED.getStatusCode()
                );
            }

            license.setAssignee(null);
            license.setExpireAt(null);
            driverLicenseRepository.save(license);
        }

        Optional<DriverAdditionalIdentity> optionalAdditional = driverAdditionalIdentityRepository.findFirstByDriverIdOrderByVersionDesc(request.getDriverId());

        if (optionalAdditional.isPresent()) {
            DriverAdditionalIdentity additionalInfo = optionalAdditional.get();

            if (additionalInfo.getVerificationStatus() != VerificationStatus.VERIFIED) {
                throw new DriverException(
                        DriverVerificationStatusDictionary.ALL_DOCS_MUST_BE_VERIFIED.getMessage(),
                        DriverVerificationStatusDictionary.ALL_DOCS_MUST_BE_VERIFIED.getStatusCode()
                );
            }
            additionalInfo.setAssignee(null);
            additionalInfo.setExpireAt(null);
            driverAdditionalIdentityRepository.save(additionalInfo);
        }

        // Update registration status
        driver.setRegistrationStatus(RegistrationStatus.VERIFIED);
        driverRepository.save(driver);

        // Release identity lock last
        identity.setAssignee(null);
        identity.setExpireAt(null);
        driverIdentityRepository.save(identity);

        String verifiedBy = SecurityContextHolder.getContext().getAuthentication().getName();
        DriverVerificationHistory driverVerificationHistory = DriverVerificationHistory.builder()
                .driverId(request.getDriverId())
                .verifiedBy(verifiedBy)
                .build();

        driverVerificationHistoryRepository.save(driverVerificationHistory);

        if (request.getQuestionnaire() != null && !request.getQuestionnaire().isEmpty()) {

            List<QuestionnaireAnswerResponse> questionnaireResponses = request.getQuestionnaire().stream()
                    .map(item -> QuestionnaireAnswerResponse.builder()
                            .driver_verification_history_id(driverVerificationHistory.getId().toString())
                            .question(item.getQuestion())
                            .answer(item.getAnswer())
                            .comment(item.getComment())
                            .build())
                    .collect(Collectors.toList());

            saveVerificationAudit(
                    driverVerificationHistory.getId().toString(),
                    verifiedBy,
                    questionnaireResponses
            );

        } else {
            log.warn("Final verification skipped for driverId={} — questionnaire data missing", driverVerificationHistory.getDriverId());
        }
    }

    @Async("taskExecutor")
    @Override
    public void saveVerificationAudit(String driverVerificationHistoryId, String verifiedBy, List<QuestionnaireAnswerResponse> responses) {
        List<DriverVerificationQa> audits = responses.stream()
                .map(response -> DriverVerificationQa.builder()
                        .id(UUID.randomUUID())
                        .driverVerificationHistoryId(driverVerificationHistoryId)
                        .question(response.getQuestion())
                        .answer(response.getAnswer())
                        .comment(response.getComment())
                        .verifiedBy(verifiedBy)
                        .verifiedAt(Instant.now())
                        .build())
                .toList();

        auditRepository.saveAll(audits);
    }

}