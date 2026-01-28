package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.constant.statusdictionary.AuthStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.AccountLinkAttemptException;
import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.exception.PendingRegistrationException;
import com.technonext.ridesharing.driverservice.model.dto.internal.AccountLinkAttemptRequest;
import com.technonext.ridesharing.driverservice.model.entity.AccountLinkAttempt;
import com.technonext.ridesharing.driverservice.model.entity.Driver;
import com.technonext.ridesharing.driverservice.model.entity.PendingRegistration;
import com.technonext.ridesharing.driverservice.model.enums.AccountLinkStatus;
import com.technonext.ridesharing.driverservice.repository.AccountLinkAttemtRepository;
import com.technonext.ridesharing.driverservice.service.AccountLinkAttemtService;
import com.technonext.ridesharing.driverservice.service.DriverService;
import com.technonext.ridesharing.driverservice.service.PendingRegistrationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class AccountLinkAttemptServiceImpl implements AccountLinkAttemtService {

    private final AccountLinkAttemtRepository accountLinkAttemtRepository;
    private final DriverService driverService;
    private final PendingRegistrationService pendingRegistrationService;

    @Override
    @Transactional
    public AccountLinkAttempt createAccountLinkAttempt(AccountLinkAttemptRequest request) throws DriverException, PendingRegistrationException {

        Driver driver = driverService.findById(request.getDriverId()) ;
        PendingRegistration pendingRegistration = (Objects.nonNull(request.getPendingRegistrationId()) ? pendingRegistrationService.findById(request.getPendingRegistrationId()) : null);
        AccountLinkAttempt entity = mapRequestToEntity(request, driver, pendingRegistration);
        return accountLinkAttemtRepository.save(entity);
    }

    @Override
    public AccountLinkAttempt findByMobileNumberAndPendingRegistrationIdAndStatus(String mobileNumber, Long pendingRegistrationId, AccountLinkStatus status) {
        return accountLinkAttemtRepository.findByMobileNumberAndPendingRegistrationId(mobileNumber, pendingRegistrationId, status.name());
    }

    @Override
    public AccountLinkAttempt updatedByConfirmedAt(AccountLinkAttempt accountLinkAttempt, Instant confirmedAt, String status) {
        accountLinkAttempt.setConfirmedAt(confirmedAt);
        accountLinkAttempt.setStatus(status);
        return accountLinkAttemtRepository.save(accountLinkAttempt);
    }

    @Override
    @Transactional
    public void updatedByStatus(AccountLinkAttempt entity, String status) {
        entity.setStatus(status);
        accountLinkAttemtRepository.save(entity);
    }


    @Override
    public boolean noExistingAccountLinkedAttempt(Long pendingRegistrationId, Long driverId, String status) {
        return accountLinkAttemtRepository.noExistingAccountLinkAttemptByDriverIdAndPendingRegistrationIdAndStatus(pendingRegistrationId, driverId, status);
    }

    @Override
    public AccountLinkAttempt findById(String accountLinkAttemptId) throws AccountLinkAttemptException {
        return accountLinkAttemtRepository.findByPid(accountLinkAttemptId)
                .orElseThrow(() -> new AccountLinkAttemptException(
                        AuthStatusDictionary.ACCOUNT_LINK_ATTEMPT_NOT_FOUND.getMessage(),
                        AuthStatusDictionary.ACCOUNT_LINK_ATTEMPT_NOT_FOUND.getStatusCode()
                ));
    }

    @Override
    public AccountLinkAttempt findByPendingRegistrationIdAndDriverIdAndStatus(Long pendingRegistrationId, Long driverId, String status){
        return accountLinkAttemtRepository.findByPendingRegistrationIdAndDriverIdAndStatus(pendingRegistrationId, driverId, status);
    }

    private AccountLinkAttempt mapRequestToEntity(AccountLinkAttemptRequest request, Driver driver, PendingRegistration pendingRegistration) {
        AccountLinkAttempt attempt = new AccountLinkAttempt();
        attempt.setDriver(driver);
        attempt.setPendingRegistration(pendingRegistration);
        attempt.setMobileNumber(request.getMobileNumber());
        attempt.setStatus(request.getResponseStatus());
        attempt.setSubmittedAt(request.getSubmittedAt());
        attempt.setConfirmedAt(request.getConfirmedAt());
        return attempt;
    }
}
