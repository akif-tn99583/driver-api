package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    Optional<RefreshToken> findByDriverIdAndDeviceId(String driverId, String deviceId);

    @Modifying
    @Query("UPDATE RefreshToken r SET r.active = false WHERE r.driverId = :driverId")
    void deactivateAllDriverTokens(@Param("driverId") String driverId);

    @Modifying
    @Query("UPDATE RefreshToken r SET r.active = false WHERE r.driverId = :driverId AND r.deviceId = :deviceId")
    void deactivateByDriverIdAndDeviceId(@Param("driverId") String driverId, @Param("deviceId") String deviceId);

    @Query("SELECT r FROM RefreshToken r WHERE r.driverId = :driverId AND r.active = true")
    List<RefreshToken> findAllActiveByDriverId(@Param("driverId") String driverId);

    boolean existsByDriverIdAndDeviceIdAndActiveTrue(String driverId, String deviceId);

    boolean existsByTokenAndActiveTrue(String token);
}
