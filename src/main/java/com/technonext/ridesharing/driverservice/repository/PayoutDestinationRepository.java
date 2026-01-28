package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.PayoutDestination;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PayoutDestinationRepository extends JpaRepository<PayoutDestination, Long> {

    boolean existsByDriverIdAndPaymentMethodId(@NotBlank String driverId, @NotBlank String paymentMethodId);

    Optional<PayoutDestination> findByDriverIdAndPaymentMethodId(String driverId, String paymentMethodId);
    Optional<PayoutDestination> findByDriverIdAndIsPrimaryTrue(String driverId);

    long countByDriverIdAndIsActiveTrue(String driverId);
}
