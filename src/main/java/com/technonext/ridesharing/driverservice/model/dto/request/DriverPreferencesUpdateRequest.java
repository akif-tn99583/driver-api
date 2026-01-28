package com.technonext.ridesharing.driverservice.model.dto.request;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverPreferencesUpdateRequest {
  private List<ServiceUpdateRequest> services;

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class ServiceUpdateRequest {
    private String category;
    private Boolean selected; // Optional - only update if present
    private List<PreferenceUpdateRequest> preferences;
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class PreferenceUpdateRequest {
    private String name;
    private Boolean selected; // Optional - only update if present
  }
}