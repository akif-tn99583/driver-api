package com.technonext.ridesharing.driverservice.repository.preferences;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import com.technonext.ridesharing.driverservice.model.entity.Preference;

@Repository
public interface PreferenceRepository extends JpaRepository<Preference, Long>, QuerydslPredicateExecutor<Preference> {
}
