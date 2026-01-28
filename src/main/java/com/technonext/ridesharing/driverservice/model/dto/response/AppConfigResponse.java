package com.technonext.ridesharing.driverservice.model.dto.response;

import com.technonext.ridesharing.driverservice.model.dto.internal.CountryConfigDTO;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class AppConfigResponse {
    private String configVersion;
    private String userAppRedirectionUrl;
    private String onboardingImagePath;
    private String termsUrl;
    private String privacyPolicyUrl;
    private List<CountryConfigDTO> supportedCountries;
}

