package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.model.dto.request.DevicePermissionRequest;
import com.technonext.ridesharing.driverservice.model.entity.DevicePermission;
import com.technonext.ridesharing.driverservice.repository.DevicePermissionRepository;
import com.technonext.ridesharing.driverservice.security.util.SecurityUtils;
import com.technonext.ridesharing.driverservice.service.DevicePermissionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;

@Service
@RequiredArgsConstructor
public class DevicePermissionServiceImpl implements DevicePermissionService {

    private final DevicePermissionRepository repository;
    private final SecurityUtils securityUtils;

    @Override
    @Transactional
    public void saveOrUpdatePermissions(DevicePermissionRequest devicePermissionRequest) {

        String driverId = securityUtils.getCurrentDriverId();

        DevicePermission entity = repository.findByDriverId(driverId)
                .orElse(DevicePermission.builder()
                        .driverId(driverId)
                        .permissions(new HashSet<>())
                        .build());

        entity.setPermissions(devicePermissionRequest.getPermissions());
        repository.save(entity);
    }
}
