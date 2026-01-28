package com.technonext.ridesharing.driverservice.config.seeders;

import com.technonext.ridesharing.driverservice.model.entity.PaymentMethod;
import com.technonext.ridesharing.driverservice.model.enums.MethodType;
import com.technonext.ridesharing.driverservice.model.enums.RegulatoryStatus;
import com.technonext.ridesharing.driverservice.repository.PaymentMethodRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PaymentMethodDataSeeder {

    private final PaymentMethodRepository repository;

    public PaymentMethodDataSeeder(PaymentMethodRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void seed() {
        if (repository.count() == 0) {
            List<PaymentMethod> methods = List.of(
                    PaymentMethod.builder()
                            .methodCode("TRAN")
                            .methodName("bKash")
                            .methodType(MethodType.MOBILE_MONEY)
                            .methodCategory("CREDIT_TRANSFER")
                            .countryCode("BD")
                            .providerName("bKash Limited")
                            .kycRequired(true)
                            .amlMonitoring(true)
                            .displayOrder(1)
                            .regulatoryStatus(RegulatoryStatus.APPROVED)
                            .isActive(true)
                            .build(),

                    PaymentMethod.builder()
                            .methodCode("TRAN")
                            .methodName("Nagad")
                            .methodType(MethodType.MOBILE_MONEY)
                            .methodCategory("CREDIT_TRANSFER")
                            .countryCode("BD")
                            .providerName("Nagad Limited")
                            .kycRequired(true)
                            .amlMonitoring(true)
                            .displayOrder(2)
                            .regulatoryStatus(RegulatoryStatus.APPROVED)
                            .isActive(true)
                            .build(),

                    PaymentMethod.builder()
                            .methodCode("TRAN")
                            .methodName("Upay")
                            .methodType(MethodType.MOBILE_MONEY)
                            .methodCategory("CREDIT_TRANSFER")
                            .countryCode("BD")
                            .providerName("UCB Fintech Company Limited")
                            .kycRequired(true)
                            .amlMonitoring(true)
                            .displayOrder(3)
                            .regulatoryStatus(RegulatoryStatus.APPROVED)
                            .isActive(true)
                            .build(),

                    PaymentMethod.builder()
                            .methodCode("TRAN")
                            .methodName("Rocket")
                            .methodType(MethodType.MOBILE_MONEY)
                            .methodCategory("CREDIT_TRANSFER")
                            .countryCode("BD")
                            .providerName("Dutch-Bangla Bank Limited")
                            .kycRequired(true)
                            .amlMonitoring(true)
                            .displayOrder(4)
                            .regulatoryStatus(RegulatoryStatus.APPROVED)
                            .isActive(true)
                            .build(),

                    PaymentMethod.builder()
                            .methodCode("WIRE")
                            .methodName("Bank Transfer")
                            .methodType(MethodType.BANK_TRANSFER)
                            .methodCategory("CREDIT_TRANSFER")
                            .countryCode("BD")
                            .kycRequired(true)
                            .amlMonitoring(true)
                            .displayOrder(5)
                            .regulatoryStatus(RegulatoryStatus.APPROVED)
                            .isActive(true)
                            .build(),

                    PaymentMethod.builder()
                            .methodCode("CARD")
                            .methodName("Visa")
                            .methodType(MethodType.CARD)
                            .methodCategory("CARD_PAYMENT")
                            .countryCode("BD")
                            .providerName("Visa Inc.")
                            .kycRequired(true)
                            .amlMonitoring(true)
                            .displayOrder(6)
                            .regulatoryStatus(RegulatoryStatus.APPROVED)
                            .isActive(true)
                            .build(),

                    PaymentMethod.builder()
                            .methodCode("CARD")
                            .methodName("Mastercard")
                            .methodType(MethodType.CARD)
                            .methodCategory("CARD_PAYMENT")
                            .countryCode("BD")
                            .providerName("Mastercard Inc.")
                            .kycRequired(true)
                            .amlMonitoring(true)
                            .displayOrder(7)
                            .regulatoryStatus(RegulatoryStatus.APPROVED)
                            .isActive(true)
                            .build()
            );

            repository.saveAll(methods);
        }
    }
}
