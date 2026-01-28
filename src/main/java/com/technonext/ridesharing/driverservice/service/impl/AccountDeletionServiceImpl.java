package com.technonext.ridesharing.driverservice.service.impl;

import com.datastax.oss.driver.api.core.DriverException;
import com.technonext.ridesharing.driverservice.model.dto.internal.DeletionEligibilityReasonDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.DeletionEligibilityResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.DeletionReasonDTO;
import com.technonext.ridesharing.driverservice.model.enums.DeletionEligibilityFailureReason;
import com.technonext.ridesharing.driverservice.model.enums.DeletionReason;
import com.technonext.ridesharing.driverservice.repository.DriverRepository;
import com.technonext.ridesharing.driverservice.security.util.SecurityUtils;
import com.technonext.ridesharing.driverservice.service.AccountDeletionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Service
@RequiredArgsConstructor
@Log4j2
@Transactional
public class AccountDeletionServiceImpl implements AccountDeletionService {

    private final SecurityUtils securityUtils;

    private final DriverRepository driverRepository;

    private final Map<String, Boolean> lastResultWasFailure = new ConcurrentHashMap<>();

    @Override
    public DeletionEligibilityResponse checkDeletionEligibility() throws DriverException {
        String driverId = securityUtils.getCurrentUserId();

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {

            Future<List<DeletionEligibilityFailureReason>> tripsFuture =
                    executor.submit(() -> checkTripConditions(driverId));

            Future<List<DeletionEligibilityFailureReason>> balanceFuture =
                    executor.submit(() -> checkBalanceConditions(driverId));

            Future<Optional<DeletionEligibilityFailureReason>> suspensionFuture =
                    executor.submit(() -> checkSuspensionStatus(driverId));

            List<DeletionEligibilityFailureReason> reasons = new ArrayList<>();
            reasons.addAll(tripsFuture.get());
            reasons.addAll(balanceFuture.get());
            suspensionFuture.get().ifPresent(reasons::add);

            // DEV-ONLY: enforce 50%-ish behaviour
            reasons = enforceDevToggle(driverId, reasons);

            // Sort by priority
            List<DeletionEligibilityFailureReason> sortedReasons =
                    reasons.stream()
                            .sorted(Comparator.comparingInt(DeletionEligibilityFailureReason::getPriority))
                            .toList();

            boolean eligible = sortedReasons.isEmpty();

            List<DeletionEligibilityReasonDTO> reasonDtos = sortedReasons.stream()
                    .map(r -> new DeletionEligibilityReasonDTO(
                            r.getCode(),
                            r.getTitle(),
                            r.getDescription()
                    ))
                    .toList();

            return DeletionEligibilityResponse.builder()
                    .eligible(eligible)
                    .reasons(reasonDtos)
                    .build();

        } catch (Exception e) {
            log.error("Eligibility check failed", e);
            return buildTechnicalErrorResponse();
        }
    }

    @Override
    public List<DeletionReasonDTO> getDeletionReasons() {
        return Arrays.stream(DeletionReason.values())
                .map(r -> new DeletionReasonDTO(r.getId(), r.getLabel()))
                .toList();
    }

    private List<DeletionEligibilityFailureReason> enforceDevToggle(
            String driverId,
            List<DeletionEligibilityFailureReason> currentReasons
    ) {
        boolean currentFailed = !currentReasons.isEmpty();
        boolean lastFailed = lastResultWasFailure.getOrDefault(driverId, false);

        // DEV RULE 1: If driver failed last time, force success this time.
        if (currentFailed && lastFailed) {
            log.debug("DEV toggle: overriding failure to success for driver {}", driverId);
            currentReasons = List.of();  // force success
            currentFailed = false;
        }

        // DEV RULE 2: Auto-cleanup / update toggle memory
        if (!currentFailed) {
            lastResultWasFailure.remove(driverId);
        } else {
            lastResultWasFailure.put(driverId, true);
        }

        return currentReasons;
    }

    private List<DeletionEligibilityFailureReason> checkTripConditions(String driverId) {
        List<DeletionEligibilityFailureReason> reasons = new ArrayList<>();

        // TODO: Replace with Feign call → tripService.getDriverTripStatus(driverId)
        boolean allOngoingRidesComplete = simulateRandomBoolean();
        boolean allScheduledRidesCancelled = simulateRandomBoolean();

        if (!allOngoingRidesComplete) {
            reasons.add(DeletionEligibilityFailureReason.ACTIVE_TRIP);
        }
        if (!allScheduledRidesCancelled) {
            reasons.add(DeletionEligibilityFailureReason.SCHEDULED_TRIP);
        }

        return reasons;
    }

    private List<DeletionEligibilityFailureReason> checkBalanceConditions(String driverId) {
        List<DeletionEligibilityFailureReason> reasons = new ArrayList<>();

        // TODO: Replace with Feign call → billingService.getDriverDueBalance(driverId)
        BigDecimal dueBalance = simulateRandomMoney();

        // TODO: Replace with Feign call → walletService.getDriverWalletBalance(driverId)
        BigDecimal walletBalance = simulateRandomMoney();

        if (dueBalance.compareTo(BigDecimal.ZERO) > 0) {
            reasons.add(DeletionEligibilityFailureReason.DUE_BALANCE);
        }

        if (walletBalance.compareTo(BigDecimal.ZERO) > 0) {
            reasons.add(DeletionEligibilityFailureReason.WALLET_BALANCE);
        }

        return reasons;
    }

    private Optional<DeletionEligibilityFailureReason> checkSuspensionStatus(String driverId) {

        // TODO: Replace with Feign call → accountService.isDriverSuspended(driverId)
        boolean suspended = simulateRandomBoolean();

        if (suspended) {
            return Optional.of(DeletionEligibilityFailureReason.SUSPENDED_ACCOUNT);
        }
        return Optional.empty();
    }

    private DeletionEligibilityResponse buildTechnicalErrorResponse() {
        DeletionEligibilityFailureReason r = DeletionEligibilityFailureReason.TECHNICAL_ERROR;

        DeletionEligibilityReasonDTO dto = new DeletionEligibilityReasonDTO(
                r.getCode(),
                r.getTitle(),
                r.getDescription()
        );

        return DeletionEligibilityResponse.builder()
                .eligible(false)
                .reasons(List.of(dto))
                .build();
    }

    private boolean simulateRandomBoolean() {
        return new Random().nextBoolean();
    }

    private BigDecimal simulateRandomMoney() {
        int value = new Random().nextInt(3); // 0, 1, or 2
        if (value == 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(new Random().nextInt(100) + 1);
    }
}
