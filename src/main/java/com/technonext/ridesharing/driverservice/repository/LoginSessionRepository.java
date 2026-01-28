package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.LoginSession;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LoginSessionRepository extends JpaRepository<LoginSession, UUID> {

    Optional<LoginSession> findByDriverIdAndRevokedFalse(String driverId);

    /**
     * Revokes the active (non-revoked) session for the given driver.
     * <p>
     * Returns the number of rows updated because JPA modifying queries
     * must return an {@code int} representing affected row count.
     * Use {@code > 0} to interpret success.
     * </p>
     *
     * @return number of sessions revoked
     */
    @Modifying
    @Transactional
    @Query("""
    UPDATE LoginSession s
    SET s.revoked = true,
        s.revokedAt = :now,
        s.reason = :reason,
        s.tokenVersion = s.tokenVersion + 1
    WHERE s.driverId = :driverId
      AND s.revoked = false
""")
    int revokeActiveSession(String driverId, Instant now, String reason);

}
