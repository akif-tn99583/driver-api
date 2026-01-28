package com.technonext.ridesharing.driverservice.repository.scylla;

import com.technonext.ridesharing.driverservice.model.entity.DriverLoginRecord;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.stereotype.Repository;


import java.util.List;

@Repository
public interface DriverLoginRecordRepository extends CassandraRepository<DriverLoginRecord, DriverLoginRecord> {

    List<DriverLoginRecord> findByIdentifierTypeAndIdentifierAndLoginSessionId(
            String identifierType,
            String identifier,
            String loginSessionId
    );
}
