package com.technonext.ridesharing.driverservice.repository.scylla;

import com.technonext.ridesharing.driverservice.model.entity.scylla.DriverPreferredAddressScylla;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverPreferredAddressScyllaRepository extends CassandraRepository<DriverPreferredAddressScylla, String> {

    @Query("SELECT * FROM driver_preferred_address WHERE driver_id = :driverId")
    List<DriverPreferredAddressScylla> findByDriverId(@Param("driverId") String driverId);

    @Query("DELETE FROM driver_preferred_address WHERE driver_id = :driverId")
    void deleteAllByDriverId(@Param("driverId") String driverId);
}
