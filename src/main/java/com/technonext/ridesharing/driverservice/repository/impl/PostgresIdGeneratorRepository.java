package com.technonext.ridesharing.driverservice.repository.impl;

import com.technonext.ridesharing.driverservice.repository.IdGeneratorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PostgresIdGeneratorRepository implements IdGeneratorRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public PostgresIdGeneratorRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long getNextDriverSequenceValue() {
        return jdbcTemplate.queryForObject(
            "SELECT nextval('driver_id_seq')", Long.class);
    }

    @Override
    public Long getNextDriverRegistrationSequenceValue() {
        return jdbcTemplate.queryForObject(
                "SELECT nextval('registration_id_seq')", Long.class);
    }

    @Override
    public Long getNextRegistrationStepSequenceValue() {
        return jdbcTemplate.queryForObject(
                "SELECT nextval('registration_step_id_seq')", Long.class);
    }

    @Override
    public Long getNextDriverIdentitySequenceValue() {
        return jdbcTemplate.queryForObject(
            "SELECT nextval('identity_id_seq')", Long.class);
    }

    @Override
    public Long getNextDriverLicenseSequenceValue() {
        return jdbcTemplate.queryForObject(
                "SELECT nextval('license_id_seq')", Long.class);
    }

    @Override
    public Long getNextDriverAdditionalIdentitySequenceValue() {
        return jdbcTemplate.queryForObject(
                "SELECT nextval('additional_identity_id_seq')", Long.class);
    }

    @Override
    public Long getNextPaymentMethodSequenceValue() {
        return jdbcTemplate.queryForObject(
            "SELECT nextval('payment_method_id_seq')", Long.class);
    }

    @Override
    public Long getNextFinancialInstitutionSequenceValue() {
        return jdbcTemplate.queryForObject(
            "SELECT nextval('financial_institution_id_seq')", Long.class);
    }

    @Override
    public Long getNextBankBranchSequenceValue() {
        return jdbcTemplate.queryForObject(
            "SELECT nextval('bank_branch_id_seq')", Long.class);
    }

    @Override
    public Long getNextGeographicRegionSequenceValue() {
        return jdbcTemplate.queryForObject(
            "SELECT nextval('geographic_region_id_seq')", Long.class);
    }

    @Override
    public Long getNextPayoutDestinationSequenceValue() {
        return jdbcTemplate.queryForObject(
            "SELECT nextval('payout_destination_id_seq')", Long.class);
    }
}

