package com.technonext.ridesharing.driverservice.repository.preferences;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.technonext.ridesharing.driverservice.model.entity.ServiceCategoryRule;

@Repository
public interface ServiceCategoryRuleRepository
    extends JpaRepository<ServiceCategoryRule, Long>, QuerydslPredicateExecutor<ServiceCategoryRule> {

  @Query("select scr from ServiceCategoryRule scr join fetch scr.category where upper(scr.serviceType) = upper(:serviceType)")
  List<ServiceCategoryRule> findByServiceTypeWithCategory(@Param("serviceType") String serviceType);
}
