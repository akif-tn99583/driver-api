package com.technonext.ridesharing.driverservice.config;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.data.cassandra.core.CassandraTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;

@Component
public class ScyllaMigrationRunner {

    private final CassandraTemplate cassandraTemplate;

    public ScyllaMigrationRunner(CassandraTemplate cassandraTemplate) {
        this.cassandraTemplate = cassandraTemplate;
    }

    @PostConstruct
    public void migrate() {
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath:db/migration/scylla/*.cql");

            for (Resource resource : resources) {
                String cql = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                cassandraTemplate.getCqlOperations().execute(cql);
                System.out.println("Executed Scylla migration: " + resource.getFilename());
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to run Scylla migrations", e);
        }
    }
}
