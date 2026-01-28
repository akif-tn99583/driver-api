package com.technonext.ridesharing.driverservice.controller;

import com.technonext.ridesharing.driverservice.constant.ApiRoutes;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.PreferredAddressStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.BadRequestAlertException;
import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.model.dto.request.SetDriverPreferredAddressRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.ApiResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.PreferredAddressResponse;
import com.technonext.ridesharing.driverservice.security.constants.AuthorityConstants;
import com.technonext.ridesharing.driverservice.security.util.SecurityUtils;
import com.technonext.ridesharing.driverservice.service.PreferredAddressService;
import com.technonext.ridesharing.driverservice.util.ResponseUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import static com.technonext.ridesharing.driverservice.constant.ApiRoutes.API_VERSION_V1;

@RestController
@RequestMapping(API_VERSION_V1)
@Tag(name = "Preferred Address Management", description = "API endpoints for managing driver preferred addresses")
@RequiredArgsConstructor
@Log4j2
@Secured({AuthorityConstants.ROLE_DRIVER, AuthorityConstants.ROLE_ADMIN})
public class PreferredAddressController {

    private final PreferredAddressService preferredAddressService;
    private final SecurityUtils securityUtils;
    public static final String ENTITY_NAME = "PREFERRED_ADDRESS";
    

    @Operation(
            summary = "Set Driver Preferred Address",
            description = "Sets a preferred address for the currently authenticated driver. All existing preferred addresses will be reset."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Preferred address set successfully",
                    content = @Content(schema = @Schema(implementation = PreferredAddressResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Driver or address not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(ApiRoutes.PreferredAddressController.SET_DRIVER_PREFERRED_ADDRESS)
    public ResponseEntity<ApiResponse<PreferredAddressResponse>> setDriverPreferredAddress(
            @Valid @RequestBody SetDriverPreferredAddressRequest request) {
        String driverId = securityUtils.getCurrentDriverId();
        try {
            PreferredAddressResponse response = preferredAddressService.setDriverPreferredAddress(driverId, request);
            return ResponseEntity.ok(
                    ResponseUtils.buildResponse(
                            PreferredAddressStatusDictionary.PREFERRED_ADDRESS_SET_SUCCESS.getStatusCode(),
                            PreferredAddressStatusDictionary.PREFERRED_ADDRESS_SET_SUCCESS.getMessage(),
                            response
                    )
            );
        } catch (DriverException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorCode());
        }
    }

    @Operation(
            summary = "Reset Driver Preferred Address",
            description = "Resets all preferred addresses for the currently authenticated driver by setting isReset to true and updating reset_at timestamp."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Preferred address reset successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Driver not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(ApiRoutes.PreferredAddressController.RESET_DRIVER_PREFERRED_ADDRESS)
    public ResponseEntity<ApiResponse<Void>> resetDriverPreferredAddress() {
        String driverId = securityUtils.getCurrentDriverId();
        try {
            preferredAddressService.resetDriverPreferredAddress(driverId);
            return ResponseEntity.ok(
                    ResponseUtils.buildResponse(
                            PreferredAddressStatusDictionary.PREFERRED_ADDRESS_RESET_SUCCESS.getStatusCode(),
                            PreferredAddressStatusDictionary.PREFERRED_ADDRESS_RESET_SUCCESS.getMessage(),
                            null
                    )
            );
        } catch (DriverException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorCode());
        }
    }

    @Operation(
            summary = "Get Driver Preferred Address",
            description = "Gets the active preferred address for the currently authenticated driver (where isReset is false)."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Preferred address found",
                    content = @Content(schema = @Schema(implementation = PreferredAddressResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Driver not found or no active preferred address"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(ApiRoutes.PreferredAddressController.GET_DRIVER_PREFERRED_ADDRESS)
    public ResponseEntity<ApiResponse<PreferredAddressResponse>> getDriverPreferredAddress() {
        String driverId = securityUtils.getCurrentDriverId();
        try {
            PreferredAddressResponse response = preferredAddressService.getDriverPreferredAddress(driverId);
            if (response == null) {
                return ResponseEntity.ok(
                        ResponseUtils.buildResponse(
                                PreferredAddressStatusDictionary.PREFERRED_ADDRESS_NOT_FOUND.getStatusCode(),
                                PreferredAddressStatusDictionary.PREFERRED_ADDRESS_NOT_FOUND.getMessage(),
                                null
                        )
                );
            }
            return ResponseEntity.ok(
                    ResponseUtils.buildResponse(
                            PreferredAddressStatusDictionary.PREFERRED_ADDRESS_FETCH_SUCCESS.getStatusCode(),
                            PreferredAddressStatusDictionary.PREFERRED_ADDRESS_FETCH_SUCCESS.getMessage(),
                            response
                    )
            );
        } catch (DriverException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorCode());
        }
    }

}
