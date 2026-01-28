package com.technonext.ridesharing.driverservice.model.dto.request;

import com.technonext.ridesharing.driverservice.model.enums.DeviceAccessPermission;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DevicePermissionRequest {

    @NotEmpty(message = "Permissions must contain at least one value")
    private Set<DeviceAccessPermission> permissions;
}
