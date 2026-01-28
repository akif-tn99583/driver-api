package com.technonext.ridesharing.driverservice.repository.scylla;

import com.technonext.ridesharing.driverservice.model.entity.scylla.TokenAudit;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TokenAuditRepository extends CassandraRepository<TokenAudit, String> {
    // Optional: add custom queries if needed
}
