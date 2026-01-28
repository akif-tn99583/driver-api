package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.model.dto.response.AppConfigResponse;

public interface ConfigService {
    AppConfigResponse getAppConfig();
    String getConfigVersion();
}
