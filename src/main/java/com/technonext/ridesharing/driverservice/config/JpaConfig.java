package com.technonext.ridesharing.driverservice.config;

import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.util.Optional;

@Configuration
@EnableJpaAuditing
@EnableJpaRepositories(basePackages = "com.technonext.ridesharing.driverservice.repository")
public class JpaConfig {

    @PersistenceContext
    private EntityManager entityManager;
    /**
     * Provides the current auditor (user) for JPA auditing
     * In a real application, this would come from SecurityContextHolder or similar
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        // This is a simple implementation - in production, get the username from security context
        return () -> Optional.of("system");
    }

    /**
     * JPAQueryFactory bean for QueryDSL queries
     *
     * This is the main entry point for building type-safe queries.
     * It uses the same EntityManager as JPA repositories, ensuring
     * consistency and proper transaction management.
     *
     * @return JPAQueryFactory instance configured with the EntityManager
     */
    @Bean
    public JPAQueryFactory jpaQueryFactory() {
        return new JPAQueryFactory(entityManager);
    }

}