package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.Address;
import com.technonext.ridesharing.driverservice.model.entity.AddressType;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;


@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    boolean existsByDriverIdAndLatAndLng(String driverId, BigDecimal lat, BigDecimal lng);

    /**
     * Fetches addresses for a user filtered by address types
     *
     * @param driverId     the user ID
     * @param addressTypes list of address type names to filter by
     * @return list of addresses matching the criteria
     */
    @Query("SELECT a FROM Address a " +
            "WHERE a.driverId = :driverId " +
            "AND (:addressTypes IS NULL OR a.addressType.name IN :addressTypes) " +
            "AND a.active = true " +
            "ORDER BY a.id")
    List<Address> findAddressesByUserIdAndAddressTypes(
            @Param("driverId") String driverId,
            @Param("addressTypes") List<String> addressTypes
    );

    Integer countByDriverIdAndAddressType(String driverId, AddressType addressType);
}
