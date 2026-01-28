package com.technonext.ridesharing.driverservice.repository.preferences;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.technonext.ridesharing.driverservice.model.entity.CategoryPreferenceRule;

@Repository
public interface CategoryPreferenceRuleRepository
        extends JpaRepository<CategoryPreferenceRule, Long>, QuerydslPredicateExecutor<CategoryPreferenceRule> {
    @Query("select cpr from CategoryPreferenceRule cpr join fetch cpr.preference where cpr.serviceCategoryRule.id in :scrIds")
    List<CategoryPreferenceRule> findByServiceCategoryRuleIdsWithPreference(
            @Param("scrIds") List<Long> serviceCategoryRuleIds);
}
