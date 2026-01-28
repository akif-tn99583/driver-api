package com.technonext.ridesharing.driverservice.controller;

import com.technonext.ridesharing.driverservice.constant.ApiRoutes;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.ConfigStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.BadRequestAlertException;
import com.technonext.ridesharing.driverservice.model.dto.response.ApiResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.AppConfigResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.base.MetaData;
import com.technonext.ridesharing.driverservice.service.ConfigService;
import com.technonext.ridesharing.driverservice.util.DateTimeUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import static com.technonext.ridesharing.driverservice.constant.ApiRoutes.API_VERSION_V1;

@RestController
@RequestMapping(API_VERSION_V1)
@Tag(name = "Driver App Configuration Management", description = "API endpoints of driver's configurations")
@RequiredArgsConstructor
@Log4j2
public class ConfigController {

    private static final String ENTITY_NAME = "CONFIGURATION";
    private static final String CONFIG_VERSION_HEADER = "X-Config-Version";

    private final ConfigService configService;

    @Operation(
            summary = "Get app config data",
            description = "Returns versioned configuration data for driver app",
            security = @SecurityRequirement(name = "")
    )

    @GetMapping(ApiRoutes.ConfigController.APP_CONFIG)
    public ResponseEntity<ApiResponse<AppConfigResponse>> getAppConfig() {
        try {
            AppConfigResponse config = configService.getAppConfig();

            ApiResponse<AppConfigResponse> response = ApiResponse.<AppConfigResponse>builder()
                    .status(ConfigStatusDictionary.CONFIG_FETCHED.getStatusCode())
                    .message(ConfigStatusDictionary.CONFIG_FETCHED.getMessage())
                    .data(config)
                    .meta(MetaData.builder()
                            .timestamp(DateTimeUtils.getIsoTimestamp())
                            .build())
                    .build();

            log.info("Config fetched successfully");

            return ResponseEntity.ok()
                    .body(response);

        } catch (Exception e) {
            log.warn("Failed to fetch app config: {}", e.getMessage(), e);
            throw new BadRequestAlertException(
                    e.getMessage(), ENTITY_NAME, ConfigStatusDictionary.FAILED_FETCH_CONFIG.getStatusCode()
            );
        }
    }

    @Operation(
            summary = "Get app config version (headers only)",
            description = "Returns only configuration version header for driver app",
            security = @SecurityRequirement(name = "")
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Config version header returned successfully",
                    headers = {
                            @Header(name = "X-Config-Version", description = "Configuration version header", schema = @Schema(type = "string"))
                    }
            )
    })
    @RequestMapping(
            value = ApiRoutes.ConfigController.APP_CONFIG,
            method = RequestMethod.HEAD
    )
    public ResponseEntity<Void> getAppConfigVersionOnly() {
        try {
            String configVersion = configService.getConfigVersion();

            HttpHeaders headers = new HttpHeaders();
            headers.add(CONFIG_VERSION_HEADER, configVersion);

            log.info("HEAD request: Config version returned: {}", configVersion);

            return ResponseEntity.ok()
                    .headers(headers)
                    .build();

        } catch (Exception e) {
            log.warn("Failed to fetch config version (HEAD): {}", e.getMessage(), e);
            throw new BadRequestAlertException(
                    e.getMessage(), ENTITY_NAME, ConfigStatusDictionary.FAILED_FETCH_CONFIG_VERSION.getStatusCode()
            );
        }
    }

}
