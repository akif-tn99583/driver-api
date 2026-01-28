package com.technonext.ridesharing.driverservice.controller;

import com.technonext.ridesharing.driverservice.constant.ApiRoutes;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.DriverPreferencesStatusDictionary;
import com.technonext.ridesharing.driverservice.model.dto.request.DriverPreferencesListRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.DriverPreferencesUpdateRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.ApiResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverPreferencesResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.PaginatedResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.base.MetaData;
import com.technonext.ridesharing.driverservice.security.constants.AuthorityConstants;
import com.technonext.ridesharing.driverservice.service.DriverPreferencesService;
import com.technonext.ridesharing.driverservice.util.DateTimeUtils;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import static com.technonext.ridesharing.driverservice.constant.ApiRoutes.API_VERSION_V1;

@RestController
@RequestMapping(API_VERSION_V1)
@Tag(name = "Driver Preferences", description = "APIs for driver preferences by service type")
@RequiredArgsConstructor
@Secured({ AuthorityConstants.ROLE_DRIVER })
public class DriverPreferencesController {

    private final DriverPreferencesService driverPreferencesService;

    @Operation(summary = "Get current driver's preferences by service type")
    @GetMapping(ApiRoutes.PreferencesController.DRIVER_PREFERENCES)
    public ResponseEntity<ApiResponse<DriverPreferencesResponse>> getPreferences(
            @RequestParam("serviceType") String serviceType) {
        DriverPreferencesResponse response = driverPreferencesService.getPreferencesByServiceType(serviceType);
        return ResponseEntity.ok(ApiResponse.<DriverPreferencesResponse>builder()
                .status(DriverPreferencesStatusDictionary.PREFERENCES_FETCH_SUCCESS.getStatusCode())
                .message(DriverPreferencesStatusDictionary.PREFERENCES_FETCH_SUCCESS.getMessage())
                .data(response)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }

    @Operation(summary = "Partially update current driver's preferences (cached in Redis)")
    @PatchMapping(ApiRoutes.PreferencesController.DRIVER_PREFERENCES + "/{serviceType}")
    public ResponseEntity<ApiResponse<Void>> updatePreferencesPartial(
            @PathVariable("serviceType") String serviceType,
            @RequestBody DriverPreferencesUpdateRequest request) {
        driverPreferencesService.updateCurrentDriverPreferencesPartial(serviceType, request);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .status(DriverPreferencesStatusDictionary.PREFERENCES_UPDATE_SUCCESS.getStatusCode())
                .message(DriverPreferencesStatusDictionary.PREFERENCES_UPDATE_SUCCESS.getMessage())
                .data(null)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }

    @Operation(
            summary = "Get paginated list of drivers preferences by driver IDs",
            description = "Retrieves a paginated list of driver preferences for specific driver IDs and service type. " +
                    "Maximum page size is 100."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Drivers preferences list retrieved successfully",
                    content = @io.swagger.v3.oas.annotations.media.Content(
                            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = PaginatedResponse.class)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid request parameters"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "500",
                    description = "Internal server error"
            )
    })
    @PostMapping(ApiRoutes.PreferencesController.DRIVER_PREFERENCES)
    @Secured({AuthorityConstants.ROLE_ADMIN, AuthorityConstants.ROLE_DRIVER})
    public ResponseEntity<ApiResponse<PaginatedResponse<DriverPreferencesResponse>>> getDriversPreferencesByIds(
            @Valid @RequestBody DriverPreferencesListRequest request) {
        
        PaginatedResponse<DriverPreferencesResponse> response = 
                driverPreferencesService.getDriversPreferencesByIds(
                        request.getDriverIds(),
                        request.getServiceType(),
                        request.getPage(),
                        request.getSize()
                );
        
        return ResponseEntity.ok(ApiResponse.<PaginatedResponse<DriverPreferencesResponse>>builder()
                .status(DriverPreferencesStatusDictionary.PREFERENCES_FETCH_SUCCESS.getStatusCode())
                .message(DriverPreferencesStatusDictionary.PREFERENCES_FETCH_SUCCESS.getMessage())
                .data(response)
                .meta(MetaData.builder()
                        .timestamp(DateTimeUtils.getIsoTimestamp())
                        .build())
                .build());
    }
}
