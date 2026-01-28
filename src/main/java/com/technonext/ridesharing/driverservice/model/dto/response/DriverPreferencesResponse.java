package com.technonext.ridesharing.driverservice.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverPreferencesResponse {
  private List<ServiceCategoryDto> services;

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class ServiceCategoryDto {
    private String category;
    
    @JsonProperty("icon_url")
    private String iconUrl;
    
    @JsonProperty("disabled")
    private boolean isDisabled;
    
    @JsonProperty("selected")
    private boolean isSelected;
    
    private List<PreferenceDto> preferences;
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class PreferenceDto {
    private String name;
    
    @JsonProperty("icon_url")
    private String iconUrl;
    
    @JsonProperty("disabled")
    private boolean isDisabled;
    
    @JsonProperty("selected")
    private boolean isSelected;
  }
}
