package com.technonext.ridesharing.driverservice.controller;


import com.technonext.ridesharing.driverservice.constant.ApiRoutes;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.DevicePermissionStatusDictionary;
import com.technonext.ridesharing.driverservice.model.dto.request.DevicePermissionRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.ApiResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.base.MetaData;
import com.technonext.ridesharing.driverservice.security.constants.AuthorityConstants;
import com.technonext.ridesharing.driverservice.service.DevicePermissionService;
import com.technonext.ridesharing.driverservice.util.DateTimeUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.technonext.ridesharing.driverservice.constant.ApiRoutes.API_VERSION_V1;

@RestController
@RequestMapping(API_VERSION_V1)
@Tag(name = "Driver device permission management")
@RequiredArgsConstructor
@Log4j2
public class DevicePermissionController {

    private final DevicePermissionService service;

    @Operation(
            summary = "Save or update driver permissions",
            description = "Stores or updates permissions for login driver",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping(ApiRoutes.DevicePermissionController.DEVICE_PERMISSION)
    @Secured({AuthorityConstants.ROLE_DRIVER})
    public ResponseEntity<ApiResponse<Void>> saveOrUpdatePermissions(
            @Valid @RequestBody DevicePermissionRequest request) {
        service.saveOrUpdatePermissions(request);

        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .status(DevicePermissionStatusDictionary.PERMISSIONS_SAVED_SUCCESS.getCode())
                .message(DevicePermissionStatusDictionary.PERMISSIONS_SAVED_SUCCESS.getMessage())
                .data(null)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());

    }

}
