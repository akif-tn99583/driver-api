package com.technonext.ridesharing.driverservice.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "category_preference_rules")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryPreferenceRule {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "preference_id", nullable = false)
  private Preference preference;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "service_category_rule_id", nullable = false)
  private ServiceCategoryRule serviceCategoryRule;

  @Column(name = "is_enabled", nullable = false)
  private Boolean isEnabled;

  @Column(name = "is_selected", nullable = false)
  private Boolean isSelected;
}
