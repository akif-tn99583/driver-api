package com.technonext.ridesharing.driverservice.controller;

import com.technonext.ridesharing.driverservice.constant.ApiRoutes;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.AddressStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.AddressException;
import com.technonext.ridesharing.driverservice.exception.BadRequestAlertException;
import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.model.dto.request.CreateAddressRequest;
import com.technonext.ridesharing.driverservice.model.dto.internal.AddressDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.AddressResponseDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.ApiResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.base.MetaData;
import com.technonext.ridesharing.driverservice.security.constants.AuthorityConstants;
import com.technonext.ridesharing.driverservice.service.AddressService;
import com.technonext.ridesharing.driverservice.util.DateTimeUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

import static com.technonext.ridesharing.driverservice.constant.ApiRoutes.API_VERSION_V1;

@RestController
@RequestMapping(API_VERSION_V1)
@Tag(name = "Driver Address Management", description = "APIs for driver saved addresses")
@RequiredArgsConstructor
@Log4j2
@Validated
@Secured({AuthorityConstants.ROLE_DRIVER})
public class AddressController {

    public static final String ENTITY_NAME = "ADDRESSES";
    private static final List<String> DEFAULT_ADDRESS_TYPES = Arrays.asList("HOME", "WORK", "SAVED");

    private final AddressService addressService;

    @Operation(
            summary = "Save a new driver address",
            description = "Stores a new address for the authenticated driver",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping(ApiRoutes.AddressController.ADDRESSES)
    public ResponseEntity<ApiResponse<AddressDTO>> saveDriverAddress(
            @Valid @RequestBody CreateAddressRequest request) {

        try {
            AddressDTO savedAddress = addressService.saveAddress(request);

            return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<AddressDTO>builder()
                    .status(AddressStatusDictionary.ADDRESS_SAVED_SUCCESS.getStatusCode())
                    .message(AddressStatusDictionary.ADDRESS_SAVED_SUCCESS.getMessage())
                    .data(savedAddress)
                    .meta(MetaData.builder()
                            .timestamp(DateTimeUtils.getIsoTimestamp())
                            .build())
                    .build());

        } catch (AddressException | DriverException ex) {
            throw new BadRequestAlertException(ex.getMessage(), ENTITY_NAME, ex.getErrorCode());
        }
    }


    @Operation(
            summary = "Update an existing address",
            description = "Updates an existing address belonging to the current driver by address ID."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Address updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Address/AddressType not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping(ApiRoutes.AddressController.ADDRESSES_BY_ID)
    public ResponseEntity<ApiResponse<AddressDTO>> updateAddress(
            @PathVariable("addressId") @NotNull Long addressId,
            @Valid @RequestBody CreateAddressRequest request
    ) {
        try {
            AddressDTO updatedAddress = addressService.updateAddress(addressId, request);

            ApiResponse<AddressDTO> response = ApiResponse.<AddressDTO>builder()
                    .status(AddressStatusDictionary.ADDRESS_UPDATE_SUCCESS.getStatusCode())
                    .message(AddressStatusDictionary.ADDRESS_UPDATE_SUCCESS.getMessage())
                    .data(updatedAddress)
                    .meta(MetaData.builder()
                            .timestamp(DateTimeUtils.getIsoTimestamp())
                            .build())
                    .build();

            return ResponseEntity.ok(response);

        } catch (AddressException | DriverException ex) {
            throw new BadRequestAlertException(ex.getMessage(), ENTITY_NAME, ex.getErrorCode());
        }
    }

    /**
     * Fetches the saved addresses for the currently authenticated driver.
     *
     * @param addressTypes Optional list of address type names (e.g., HOME, WORK, SAVED) to filter results.
     *                     If empty or null, defaults HOME, WORK, SAVED.
     * @return API response containing grouped addresses by type.
     */
    @Operation(
            summary = "Fetch driver's saved addresses",
            description = "Retrieves the list of saved addresses for the authenticated driver. "
                    + "Supports optional filtering by address type (e.g., HOME, WORK, SAVED). "
                    + "If no address types are provided, defaults to HOME, WORK, SAVED.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping(ApiRoutes.AddressController.ADDRESSES)
    public ResponseEntity<ApiResponse<List<AddressResponseDTO>>> fetchUserAddresses(
            @RequestParam(name = "addressTypes", required = false) List<String> addressTypes) {

        try {
            // Set default address types if the list is empty or null
            List<String> finalAddressTypes = CollectionUtils.isEmpty(addressTypes)
                    ? DEFAULT_ADDRESS_TYPES
                    : addressTypes;

            List<AddressResponseDTO> addresses = addressService.getUserAddressesByAddressTypes(finalAddressTypes);

            ApiResponse<List<AddressResponseDTO>> response = ApiResponse.<List<AddressResponseDTO>>builder()
                    .status(AddressStatusDictionary.ADDRESS_FETCH_SUCCESS.getStatusCode())
                    .message(AddressStatusDictionary.ADDRESS_FETCH_SUCCESS.getMessage())
                    .data(addresses)
                    .meta(MetaData.builder()
                            .timestamp(DateTimeUtils.getIsoTimestamp())
                            .build())
                    .build();

            return ResponseEntity.ok(response);
        } catch (AddressException | DriverException ex) {
            throw new BadRequestAlertException(ex.getMessage(), ENTITY_NAME, ex.getErrorCode());
        }
    }


    @Operation(
            summary = "Delete an address",
            description = "Permanently deletes an address belonging to the current driver from the database"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Address deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Address not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping(ApiRoutes.AddressController.ADDRESSES_BY_ID)
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @PathVariable("addressId") @NotNull Long addressId
    ) {
        try {
            addressService.deleteAddress(addressId);

            ApiResponse<Void> response = ApiResponse.<Void>builder()
                    .status(AddressStatusDictionary.ADDRESS_DELETE_SUCCESS.getStatusCode())
                    .message(AddressStatusDictionary.ADDRESS_DELETE_SUCCESS.getMessage())
                    .meta(MetaData.builder()
                            .timestamp(DateTimeUtils.getIsoTimestamp())
                            .build())
                    .build();

            return ResponseEntity.ok(response);

        } catch (AddressException ex) {
            throw new BadRequestAlertException(ex.getMessage(), ENTITY_NAME, ex.getErrorCode());
        }
    }
}
