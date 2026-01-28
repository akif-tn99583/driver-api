package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.constant.statusdictionary.PaymentStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.PayoutDestinationException;
import com.technonext.ridesharing.driverservice.exception.ValidationException;
import com.technonext.ridesharing.driverservice.model.dto.internal.PayoutDestinationDTO;
import com.technonext.ridesharing.driverservice.model.dto.request.PayoutDestinationRequest;
import com.technonext.ridesharing.driverservice.model.entity.PaymentMethod;
import com.technonext.ridesharing.driverservice.model.entity.PayoutDestination;
import com.technonext.ridesharing.driverservice.model.enums.MethodType;
import com.technonext.ridesharing.driverservice.model.mapper.PayoutDestinationMapper;
import com.technonext.ridesharing.driverservice.repository.PaymentMethodRepository;
import com.technonext.ridesharing.driverservice.repository.PayoutDestinationRepository;
import com.technonext.ridesharing.driverservice.service.PayoutDestinationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Optional;

@Service
@Transactional
@Log4j2
@RequiredArgsConstructor
public class PayoutDestinationServiceImpl implements PayoutDestinationService {
    private final PayoutDestinationRepository payoutDestinationRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final PayoutDestinationMapper payoutDestinationMapper;

    @Override
    public PayoutDestinationDTO addPayoutDestination(PayoutDestinationRequest request) throws PayoutDestinationException, ValidationException {
        String driverId = getCurrentDriverId();
        log.info("Adding/updating payout destination for driver: {}, paymentMethodId: {}", driverId, request.getPaymentMethodId());

        // Validate payment method exists and get its type
        PaymentMethod paymentMethod = paymentMethodRepository.findByPid(request.getPaymentMethodId())
                .orElseThrow(() -> new PayoutDestinationException(
                        PaymentStatusDictionary.PAYMENT_METHOD_NOT_FOUND.getMessage(),
                        PaymentStatusDictionary.PAYMENT_METHOD_NOT_FOUND.getStatusCode()
                ));

        // Validate request based on payment method type
        validatePayoutDestinationRequest(request, paymentMethod.getMethodType());

        // Handle primary destination logic
        handlePrimaryDestination(driverId, request.isPrimary());

        PayoutDestination payoutDestination;

        // Fetch existing payout destination if present
        Optional<PayoutDestination> existingDestinationOpt =
                payoutDestinationRepository.findByDriverIdAndPaymentMethodId(driverId, request.getPaymentMethodId());

        if (existingDestinationOpt.isPresent()) {
            // Update existing destination
            payoutDestination = existingDestinationOpt.get();
            payoutDestination.setIsPrimary(request.isPrimary());
            payoutDestination.setIsActive(true);

            if (MethodType.MOBILE_MONEY.equals(paymentMethod.getMethodType())) {
                setMobileWalletFields(payoutDestination, request);
            } else if (MethodType.BANK_TRANSFER.equals(paymentMethod.getMethodType())) {
                setBankAccountFields(payoutDestination, request);
            }

            log.info("Updating existing payout destination with ID: {}", payoutDestination.getPid());

        } else {
            // Create new destination
            payoutDestination = createPayoutDestination(driverId, request, paymentMethod.getMethodType());
            log.info("Creating new payout destination for driver: {}", driverId);
        }

        PayoutDestination savedDestination = payoutDestinationRepository.save(payoutDestination);

        log.info("Successfully saved payout destination with ID: {} for driver: {}",
                savedDestination.getPid(), driverId);

        return payoutDestinationMapper.toDTO(savedDestination);
    }


    private void validatePayoutDestinationRequest(PayoutDestinationRequest request, MethodType methodType) throws ValidationException {
        if (MethodType.MOBILE_MONEY.equals(methodType)) {
            validateMobileWalletRequest(request);
        } else if (MethodType.BANK_TRANSFER.equals(methodType)) {
            validateBankAccountRequest(request);
        } else {
            throw new ValidationException(
                    PaymentStatusDictionary.VALIDATION_ERROR.getMessage(),
                    PaymentStatusDictionary.VALIDATION_ERROR.getStatusCode()
            );
        }
    }

    private void validateMobileWalletRequest(PayoutDestinationRequest request) throws ValidationException {
        if (!StringUtils.hasText(request.getMobileNumber())) {
            throw new ValidationException(
                    PaymentStatusDictionary.VALIDATION_ERROR.getMessage(),
                    PaymentStatusDictionary.VALIDATION_ERROR.getStatusCode()
            );
        }

        // Clear bank-related fields for mobile wallet
        if (StringUtils.hasText(request.getAccountNumber()) ||
                StringUtils.hasText(request.getFinancialInstitutionId()) ||
                StringUtils.hasText(request.getInstitutionBranchId())) {
            throw new ValidationException(
                    PaymentStatusDictionary.VALIDATION_ERROR.getMessage(),
                    PaymentStatusDictionary.VALIDATION_ERROR.getStatusCode()
            );
        }

        log.debug("Mobile wallet request validated for mobile number: ****{}",
                request.getMobileNumber().substring(Math.max(0, request.getMobileNumber().length() - 4)));
    }

    private void validateBankAccountRequest(PayoutDestinationRequest request) throws ValidationException {
        if (!StringUtils.hasText(request.getAccountNumber())) {
            throw new ValidationException(
                    PaymentStatusDictionary.VALIDATION_ERROR.getMessage(),
                    PaymentStatusDictionary.VALIDATION_ERROR.getStatusCode()
            );
        }

        if (!StringUtils.hasText(request.getFinancialInstitutionId())) {
            throw new ValidationException(
                    PaymentStatusDictionary.VALIDATION_ERROR.getMessage(),
                    PaymentStatusDictionary.VALIDATION_ERROR.getStatusCode()
            );
        }

        if (!StringUtils.hasText(request.getInstitutionBranchId())) {
            throw new ValidationException(
                    PaymentStatusDictionary.VALIDATION_ERROR.getMessage(),
                    PaymentStatusDictionary.VALIDATION_ERROR.getStatusCode()
            );
        }

        if (!StringUtils.hasText(request.getGeographicRegionId())) {
            throw new ValidationException(
                    PaymentStatusDictionary.VALIDATION_ERROR.getMessage(),
                    PaymentStatusDictionary.VALIDATION_ERROR.getStatusCode()
            );
        }

        if (!StringUtils.hasText(request.getAccountHolderName())) {
            throw new ValidationException(
                    PaymentStatusDictionary.VALIDATION_ERROR.getMessage(),
                    PaymentStatusDictionary.VALIDATION_ERROR.getStatusCode()
            );
        }

        // Clear mobile wallet fields for bank account
        if (StringUtils.hasText(request.getMobileNumber())) {
            throw new ValidationException(
                    PaymentStatusDictionary.VALIDATION_ERROR.getMessage(),
                    PaymentStatusDictionary.VALIDATION_ERROR.getStatusCode()
            );
        }

        log.debug("Bank account request validated for account: ****{}",
                request.getAccountNumber().substring(Math.max(0, request.getAccountNumber().length() - 4)));
    }

    private void handlePrimaryDestination(String driverId, boolean isPrimary) {
        if (isPrimary) {
            // Check if driver already has a primary destination
            Optional<PayoutDestination> existingPrimary = payoutDestinationRepository.findByDriverIdAndIsPrimaryTrue(driverId);
            if (existingPrimary.isPresent()) {
                // Update existing primary to non-primary
                existingPrimary.get().setIsPrimary(false);
                payoutDestinationRepository.save(existingPrimary.get());
                log.info("Updated existing primary destination to non-primary for driver: {}", driverId);
            }
        } else {
            // If this is the first destination for the driver, make it primary by default
            long existingDestinationsCount = payoutDestinationRepository.countByDriverIdAndIsActiveTrue(driverId);
            if (existingDestinationsCount == 0) {
                isPrimary = true;
                log.info("Setting first destination as primary for driver: {}", driverId);
            }
        }
    }

    private PayoutDestination createPayoutDestination(String driverId, PayoutDestinationRequest request, MethodType methodType) {
        PayoutDestination destination = new PayoutDestination();

        // Set common fields
        destination.setDriverId(driverId);
        destination.setPaymentMethodId(request.getPaymentMethodId());
        destination.setIsPrimary(request.isPrimary());
        destination.setIsActive(true);

        // Set fields based on payment method type
        if (MethodType.MOBILE_MONEY.equals(methodType)) {
            setMobileWalletFields(destination, request);
        } else if (MethodType.BANK_TRANSFER.equals(methodType)) {
            setBankAccountFields(destination, request);
        }

        return destination;
    }

    private void setMobileWalletFields(PayoutDestination destination, PayoutDestinationRequest request) {
        destination.setMobileNumber(request.getMobileNumber());

        // Clear bank-related fields
        destination.setFinancialInstitutionId(null);
        destination.setInstitutionBranchId(null);
        destination.setGeographicRegionId(null);
        destination.setAccountNumber(null);
        destination.setAccountHolderName(null);
        destination.setRoutingNumber(null);

        log.debug("Mobile wallet destination created for mobile: ****{}",
                request.getMobileNumber().substring(Math.max(0, request.getMobileNumber().length() - 4)));
    }

    private void setBankAccountFields(PayoutDestination destination, PayoutDestinationRequest request) {
        destination.setFinancialInstitutionId(request.getFinancialInstitutionId());
        destination.setInstitutionBranchId(request.getInstitutionBranchId());
        destination.setGeographicRegionId(request.getGeographicRegionId());
        destination.setAccountNumber(request.getAccountNumber());
        destination.setAccountHolderName(request.getAccountHolderName());
        destination.setRoutingNumber(request.getRoutingNumber());

        // Clear mobile wallet fields
        destination.setMobileNumber(null);

        log.debug("Bank account destination created for account: ****{} at institution: {}",
                request.getAccountNumber().substring(Math.max(0, request.getAccountNumber().length() - 4)),
                request.getFinancialInstitutionId());
    }

    private String getCurrentDriverId() {
        // This would typically get the driver ID from security context
        // For now, returning a placeholder - implement based on your security setup
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
