package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.Driver;
import com.technonext.ridesharing.driverservice.repository.custom.DriverCustomRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Main Driver Repository Interface
 * <p>
 * Combines JPA Repository, QueryDSL support, and custom query methods
 */
@Repository
public interface DriverRepository extends
        JpaRepository<Driver, Long>,
        QuerydslPredicateExecutor<Driver>, JpaSpecificationExecutor<Driver>,
        DriverCustomRepository {



    /**
     * Find driver by mobile number
     */
    Optional<Driver> findByMobileNumber(String mobileNumber);

    /**
     * Check if mobile number exists
     */
    boolean existsByMobileNumber(String mobileNumber);

    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Find driver by social auth provider and social ID
     */

    /**
     * Check if driver exists by public ID (pid)
     */
    boolean existsByPid(String pid);

    /**
     * Find driver by public ID (pid)
     */
    Optional<Driver> findByPid(String pid);

    /**
     * Find a driver by email
     */
    Optional<Driver> findByEmail(String email);

    /**
     * Find drivers by list of PIDs with pagination
     */
    Page<Driver> findByPidIn(List<String> pids, Pageable pageable);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Driver d SET d.totalTripsCompleted = d.totalTripsCompleted + 1 WHERE d.pid = :pid")
    void incrementTotalTripsCompleted(@Param("pid") String pid);

    Page<Driver> findByMobileNumberContainingIgnoreCase(String mobileNumber, Pageable pageable);

    Page<Driver> findByFullNameContainingIgnoreCase(String fullName, Pageable pageable);

    Page<Driver> findByMobileNumberContainingIgnoreCaseAndFullNameContainingIgnoreCase(String mobileNumber, String fullName, Pageable pageable);

    @Query("SELECT d FROM Driver d WHERE d.deletionRequestedAt IS NOT NULL AND d.deletionRequestedAt < :beforeDate")
    List<Driver> findDriversForPermanentDeletion(@Param("beforeDate") Instant beforeDate);
}
