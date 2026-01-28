package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.model.dto.request.DriverPreferencesUpdateRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverPreferencesResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.PaginatedResponse;

import java.util.List;

public interface DriverPreferencesService {

    DriverPreferencesResponse getPreferencesByServiceType(String serviceType);

    void updateCurrentDriverPreferencesPartial(String serviceType, DriverPreferencesUpdateRequest request);

    PaginatedResponse<DriverPreferencesResponse> getDriversPreferencesByIds(List<String> driverIds, String serviceType, int page, int size);
}
