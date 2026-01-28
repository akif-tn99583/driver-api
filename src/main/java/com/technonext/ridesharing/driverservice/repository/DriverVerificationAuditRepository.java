package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.DriverVerificationQa;
import org.springframework.data.cassandra.repository.CassandraRepository;

public interface DriverVerificationAuditRepository extends CassandraRepository<DriverVerificationQa, String> {

}