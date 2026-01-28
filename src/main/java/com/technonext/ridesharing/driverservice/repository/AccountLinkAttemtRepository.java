package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.AccountLinkAttempt;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountLinkAttemtRepository extends JpaRepository<AccountLinkAttempt, Long> {
    @Query("""
            SELECT CASE 
                       WHEN COUNT(a) = 0 THEN true 
                       ELSE false 
                   END
            FROM AccountLinkAttempt a
            WHERE a.pendingRegistration.id = :pendingRegistrationId
              AND a.driver.id = :driverId
              AND a.status = :status
            """)
    boolean noExistingAccountLinkAttemptByDriverIdAndPendingRegistrationIdAndStatus(@Param("pendingRegistrationId") Long pendingRegistrationId,
                                                                            @Param("driverId") Long driverId,
                                                                            @Param("status") String status);

    @Query("""
                SELECT a
                FROM AccountLinkAttempt a
                WHERE a.mobileNumber = :mobileNumber
                  AND a.pendingRegistration.id = :pendingRegistrationId
                  AND a.status = :status
            """)
    AccountLinkAttempt findByMobileNumberAndPendingRegistrationId(
            @Param("mobileNumber") String mobileNumber,
            @Param("pendingRegistrationId") Long pendingRegistrationId,
            @Param("status") String status
    );

    @Query("""
                SELECT a
                FROM AccountLinkAttempt a
                WHERE a.pendingRegistration.id = :pendingRegistrationId
                AND a.driver.id = :driverId
                AND a.status = :status
            """)
    AccountLinkAttempt findByPendingRegistrationIdAndDriverIdAndStatus(@Param("pendingRegistrationId") Long pendingRegistrationId,
                                                                       @Param("driverId") Long driverId,
                                                                       @Param("status") String status);

    @Query("""
                SELECT a
                FROM AccountLinkAttempt a
                WHERE a.pid = :accountLinkAttemptId
            """)
    Optional<AccountLinkAttempt> findByPid(@Param("accountLinkAttemptId") String accountLinkAttemptId);
}
