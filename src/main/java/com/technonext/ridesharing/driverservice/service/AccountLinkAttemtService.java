package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.exception.AccountLinkAttemptException;
import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.exception.PendingRegistrationException;
import com.technonext.ridesharing.driverservice.model.dto.internal.AccountLinkAttemptRequest;
import com.technonext.ridesharing.driverservice.model.entity.AccountLinkAttempt;
import com.technonext.ridesharing.driverservice.model.enums.AccountLinkStatus;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public interface AccountLinkAttemtService {
    AccountLinkAttempt createAccountLinkAttempt(AccountLinkAttemptRequest accountLinkAttemptRequest)
            throws DriverException, PendingRegistrationException;

    AccountLinkAttempt findByMobileNumberAndPendingRegistrationIdAndStatus(String mobileNumber, Long pendingRegistrationId, AccountLinkStatus status);

    AccountLinkAttempt updatedByConfirmedAt(AccountLinkAttempt accountLinkAttempt, Instant confirmedAt, String status);

    void updatedByStatus(AccountLinkAttempt accountLinkAttempt, String status);

    boolean noExistingAccountLinkedAttempt(Long pendingRegistrationId, Long driverId, String status);

    AccountLinkAttempt findById(String accountLinkAttemptId) throws AccountLinkAttemptException;

    AccountLinkAttempt findByPendingRegistrationIdAndDriverIdAndStatus(Long pendingRegistrationId, Long driverId, String status);
}
