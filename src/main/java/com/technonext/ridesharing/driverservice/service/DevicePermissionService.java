package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.model.dto.request.DevicePermissionRequest;

public interface DevicePermissionService {
    void saveOrUpdatePermissions(DevicePermissionRequest request);
}
