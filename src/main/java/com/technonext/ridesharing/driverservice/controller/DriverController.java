package com.technonext.ridesharing.driverservice.controller;

import com.technonext.ridesharing.driverservice.constant.ApiRoutes;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.DriverStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.BadRequestAlertException;
import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.model.dto.request.AccountDeletionRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.DriverDetailsListRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.DriverListFilterRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.SocialAccountConnectOrDisconnectRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.*;
import com.technonext.ridesharing.driverservice.model.dto.response.base.MetaData;
import com.technonext.ridesharing.driverservice.security.constants.AuthorityConstants;
import com.technonext.ridesharing.driverservice.security.util.SecurityUtils;
import com.technonext.ridesharing.driverservice.service.DriverService;
import com.technonext.ridesharing.driverservice.util.DateTimeUtils;
import com.technonext.ridesharing.driverservice.util.ResponseUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.InputStream;

import static com.technonext.ridesharing.driverservice.constant.ApiRoutes.API_VERSION_V1;

@RestController
@RequestMapping(API_VERSION_V1)
@Tag(name = "Driver Profile Management", description = "API endpoints for managing drivers")
@RequiredArgsConstructor
@Log4j2
@Secured({AuthorityConstants.ROLE_DRIVER})
public class DriverController {

    private final DriverService driverService;
    private final SecurityUtils securityUtils;
    public static final String ENTITY_NAME = "DRIVER";
    

    /**
     * REST controller for retrieving the driver's profile information.
     *
     * <p>This endpoint is used to fetch the profile data of the currently authenticated driver.</p>
     *
     * @return ResponseEntity containing the driver's profile wrapped in a standardized API response format.
     */
    @Operation(
            summary = "Get Driver Profile",
            description = "Retrieves a driver profile by its unique identifier"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Driver profile found",
                    content = @Content(schema = @Schema(implementation = DriverProfileResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Driver profile not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(ApiRoutes.DriverController.PROFILE)
    public ResponseEntity<ApiResponse<DriverProfileResponse>> getProfile() {
        try {
            DriverProfileResponse response = driverService.getDriverProfileById();
            return ResponseEntity.ok(
                    ApiResponse.<DriverProfileResponse>builder()
                            .status(DriverStatusDictionary.GET_PROFILE_DATA_SUCCESS.getStatusCode())
                            .message(DriverStatusDictionary.GET_PROFILE_DATA_SUCCESS.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp()) // Consistent timestamp format
                                    .build())
                            .build()
            );
        } catch (DriverException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorCode());
        }
    }


    /**
     * REST controller for retrieving the driver's profile image.
     *
     * <p>This endpoint fetches the profile image of the currently authenticated driver
     * from MinIO storage and returns it as a binary stream with caching headers.</p>
     *
     * @return ResponseEntity containing the driver's profile image as InputStreamResource with JPEG content type.
     */
    @Operation(
            summary = "Get Driver Profile Image",
            description = "Retrieves the authenticated driver's profile image as a JPEG stream"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Driver profile image found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Profile picture does not exist."),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(ApiRoutes.DriverController.PROFILE_PICTURE)
    public ResponseEntity<InputStreamResource> getProfileImage() {
        try {
            InputStream fileStream = driverService.getProfileImage();
            if (fileStream == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(new InputStreamResource(fileStream));
        } catch (DriverException e) {
            if (e.getHttpStatus() == HttpStatus.NOT_FOUND) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorCode());
        }
    }

    @Operation(
            summary = "Get Driver Account Status",
            description = "Returns the current verification and account-related status of the authenticated driver"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Successfully fetched driver account status",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = DriverAccountStatusResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400", description = "Bad request - Driver exception or input issue",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = DriverAccountStatusResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing authentication token")
    })
    @GetMapping(
            value = ApiRoutes.DriverController.DRIVER_ACCOUNT_STATUS,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<DriverAccountStatusResponse>> getAccountStatus() {
        try {
            DriverAccountStatusResponse status = driverService.getCurrentDriverStatus();
            return ResponseEntity.ok(ApiResponse.<DriverAccountStatusResponse>builder()
                    .status(DriverStatusDictionary.ACCOUNT_STATUS.getStatusCode())
                    .message(DriverStatusDictionary.ACCOUNT_STATUS.getMessage())
                    .data(status)
                    .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                    .build());

        } catch (DriverException ex) {
            log.warn("Driver error: {} (code: {})", ex.getMessage(), ex.getErrorCode());
            throw new BadRequestAlertException(ex.getMessage(), ENTITY_NAME, ex.getErrorCode());
        }
    }

    @GetMapping("/drivers/{driverId}/mobile/delete")
    public ResponseEntity<ApiResponse<Void>> deleteDriverMobileNumber(@PathVariable("driverId") String driverId) {
        driverService.deleteMobileNumberForDriver(driverId);
        return ResponseEntity.ok().build();
    }

//    @Operation(
//            summary = "Check Deletion Conditions",
//            description = "Checks if the driver can proceed with account deletion by validating ongoing rides and scheduled rides. Called when driver clicks 'Continue' on the deletion screen."
//    )
//    @ApiResponses(value = {
//            @io.swagger.v3.oas.annotations.responses.ApiResponse(
//                    responseCode = "200", description = "Deletion conditions checked successfully",
//                    content = @Content(schema = @Schema(implementation = DeletionConditionCheckResponse.class))
//            ),
//            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Bad request - Driver exception"),
//            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing authentication token")
//    })
//    @GetMapping(
//            value = ApiRoutes.DriverController.DELETE_CONDITION_CHECK,
//            produces = MediaType.APPLICATION_JSON_VALUE
//    )
//    public ResponseEntity<ApiResponse<DeletionConditionCheckResponse>> checkDeletionConditions() throws DriverException {
//        DeletionConditionCheckResponse response = driverService.checkDeletionConditions();
//
//        return ResponseEntity.ok(ApiResponse.<DeletionConditionCheckResponse>builder()
//                .status(DriverStatusDictionary.DELETION_CONDITIONS_CHECKED.getStatusCode())
//                .message(DriverStatusDictionary.DELETION_CONDITIONS_CHECKED.getMessage())
//                .data(response)
//                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
//                .build());
//    }
//
//    @Operation(
//            summary = "Get Deletion Reason Questions",
//            description = "Returns the list of deletion reason questions that can be selected when requesting account deletion"
//    )
//    @ApiResponses(value = {
//            @io.swagger.v3.oas.annotations.responses.ApiResponse(
//                    responseCode = "200", description = "Deletion reason questions retrieved successfully",
//                    content = @Content(schema = @Schema(implementation = DeletionReasonResponse.class))
//            ),
//            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing authentication token")
//    })
//    @GetMapping(
//            value = ApiRoutes.DriverController.DELETE_REQUEST_QUESTIONS,
//            produces = MediaType.APPLICATION_JSON_VALUE
//    )
//    public ResponseEntity<ApiResponse<DeletionReasonResponse>> getDeletionReasonQuestions() {
//        DeletionReasonResponse response = driverService.getDeletionReasonQuestions();
//
//        return ResponseEntity.ok(ApiResponse.<DeletionReasonResponse>builder()
//                .status(DriverStatusDictionary.DELETION_REASONS_RETRIEVED.getStatusCode())
//                .message(DriverStatusDictionary.DELETION_REASONS_RETRIEVED.getMessage())
//                .data(response)
//                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
//                .build());
//    }

    @Operation(
            summary = "Request Account Deletion",
            description = "Requests deletion of the authenticated driver's account. Re-validates ongoing/scheduled rides, validates OTP, and stores deletion reasons. Account will be permanently deleted after grace period expires. Called when driver selects deletion reasons and clicks 'Delete Account'."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Account deletion requested successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Bad request - Driver exception, validation failure, or invalid OTP"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing authentication token")
    })
    @PostMapping(
            value = ApiRoutes.DriverController.DELETE_REQUEST,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<Void>> requestAccountDeletion(@Valid @RequestBody AccountDeletionRequest request) throws DriverException {
        driverService.requestAccountDeletion(request);

        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .status(DriverStatusDictionary.ACCOUNT_DELETION_REQUESTED.getStatusCode())
                .message(DriverStatusDictionary.ACCOUNT_DELETION_REQUESTED.getMessage())
                .data(null)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    /**
     * REST controller for retrieving the driver's profile information.
     *
     * <p>This endpoint is used to fetch the profile data by driverId.</p>
     *
     * @return ResponseEntity containing the driver's profile wrapped in a standardized API response format.
     */
    @Operation(
            summary = "Get Driver Profile by driverId",
            description = "Retrieves a driver profile by driverId"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Driver profile found",
                    content = @Content(schema = @Schema(implementation = DriverProfileResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Driver profile not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(ApiRoutes.DriverController.PROFILE_BY_ID)
    @Secured({AuthorityConstants.ROLE_ADMIN, AuthorityConstants.ROLE_USER})
    public ResponseEntity<ApiResponse<DriverResponse>> fetchDriverProfileById(
            @PathVariable("driverId") String driverId) {
        try {
            DriverResponse response = driverService.getDriverProfileById(driverId);
            return ResponseEntity.ok(
                    ApiResponse.<DriverResponse>builder()
                            .status(DriverStatusDictionary.GET_PROFILE_DATA_SUCCESS.getStatusCode())
                            .message(DriverStatusDictionary.GET_PROFILE_DATA_SUCCESS.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (DriverException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorCode());
        }
    }

    /**
     * REST controller for retrieving driver details for the currently authenticated driver.
     * This endpoint fetches driver details including assigned vehicle information from external API.
     *
     * @return ResponseEntity containing the driver's details wrapped in a standardized API response format
     */
    @Operation(
            summary = "Get Driver Details",
            description = "Retrieves driver details for the currently authenticated driver including assigned vehicle information"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Driver details found",
                    content = @Content(schema = @Schema(implementation = DriverDetailResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Driver not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(ApiRoutes.DriverController.DRIVER_DETAILS)
    @Secured({AuthorityConstants.ROLE_DRIVER})
    public ResponseEntity<ApiResponse<DriverDetailResponse>> getDriverDetails() throws DriverException, IOException {
        try {
            String driverId = securityUtils.getCurrentDriverId();
            String[] userRoles = securityUtils.getCurrentUserRoles();
            DriverDetailResponse response = driverService.getDriverDetailsById(driverId, userRoles);
            return ResponseEntity.ok(
                    ResponseUtils.buildResponse(
                            DriverStatusDictionary.GET_PROFILE_DATA_SUCCESS.getStatusCode(),
                            DriverStatusDictionary.GET_PROFILE_DATA_SUCCESS.getMessage(),
                            response)
            );
        } catch (DriverException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorCode());
        }
    }

    /**
     * REST controller for retrieving comprehensive driver details for multiple drivers with role-based information display.
     * Different roles will see different levels of information:
     * - ADMIN: All information including sensitive data
     * - DRIVER: Extended information (excluding sensitive admin data)
     * - USER: Basic information only
     *
     * @param request The request containing list of driver IDs
     * @return ResponseEntity containing the list of driver details wrapped in a standardized API response format
     */
    @Operation(
            summary = "Get Driver Details List (Paginated with Role-based Access)",
            description = "Retrieves comprehensive driver details for multiple drivers with pagination and role-based information display. " +
                    "Different roles will see different levels of information: " +
                    "ADMIN sees all information, DRIVER sees extended information, USER sees basic information only. " +
                    "Assigned vehicle information is included only when requested via includeAssignedVehicle parameter."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Driver details found",
                    content = @Content(schema = @Schema(implementation = PaginatedResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No drivers found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(ApiRoutes.DriverController.DRIVER_DETAILS_LIST)
    @Secured({AuthorityConstants.ROLE_ADMIN, AuthorityConstants.ROLE_DRIVER, AuthorityConstants.ROLE_USER})
    public ResponseEntity<ApiResponse<PaginatedResponse<DriverDetailResponse>>> getDriverDetailsList(
            @Valid @RequestBody DriverDetailsListRequest request) throws DriverException {
        String[] userRoles = securityUtils.getCurrentUserRoles();
        boolean includePreference = request.getIncludePreference() != null && request.getIncludePreference();
        PaginatedResponse<DriverDetailResponse> response = driverService.getDriverDetailsListPaginated(
                request.getDriverIds(),
                userRoles,
                request.getPage(),
                request.getSize(),
                request.getIncludeAssignedVehicle(),
                includePreference
        );
        return ResponseEntity.ok(
                ResponseUtils.buildResponse(
                        DriverStatusDictionary.GET_PROFILE_DATA_SUCCESS.getStatusCode(),
                        DriverStatusDictionary.GET_PROFILE_DATA_SUCCESS.getMessage(),
                        response
                )
        );
    }

    @GetMapping(ApiRoutes.DriverController.DRIVERS)
    @Secured(AuthorityConstants.ROLE_ADMIN)
    @Operation(
            summary = "Get paginated list of drivers",
            description = "Admin-only endpoint to retrieve a paginated list of registered drivers with their profile details.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Drivers list retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden - only admins can access this endpoint"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponse<PaginatedResponse<DriverListResponse>>> getDriversList(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page number must be 0 or greater") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "Page size must be 1 or greater") int size
    ) throws DriverException {

        PaginatedResponse<DriverListResponse> response = driverService.getDriverPaginatedList(page, size);

        return ResponseEntity.ok(
                ResponseUtils.buildResponse(
                        DriverStatusDictionary.GET_PROFILE_DATA_SUCCESS.getStatusCode(),
                        DriverStatusDictionary.GET_PROFILE_DATA_SUCCESS.getMessage(),
                        response
                )
        );
    }

    @Operation(
            summary = "Get paginated list of drivers (with filters)",
            description = "Admin-only endpoint to retrieve paginated drivers with flexible filtering options (mobile, name, status, etc.)",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @Secured(AuthorityConstants.ROLE_ADMIN)
    @PostMapping(ApiRoutes.DriverController.DRIVER_FILTER)
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Drivers list retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden - only admins can access this endpoint"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponse<PaginatedResponse<DriverListResponse>>> getDriversList(
            @Valid @RequestBody DriverListFilterRequest filterRequest,
            @ParameterObject Pageable pageable,
            @Parameter(description = "Page index (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort format: property,(asc|desc). e.g. sort=priority,desc")
            @RequestParam(required = false) String[] sort
    ) {

        PaginatedResponse<DriverListResponse> response = driverService.getDriverPaginatedList(filterRequest, pageable);

        return ResponseEntity.ok(
                ResponseUtils.buildResponse(
                        DriverStatusDictionary.DRIVER_LIST_FILTER_SUCCESS.getStatusCode(),
                        DriverStatusDictionary.DRIVER_LIST_FILTER_SUCCESS.getMessage(),
                        response
                )
        );
    }

    @Operation(
            summary = "Connect driver social account",
            description = "Connects or authenticates a driver's social account (e.g., Google, Facebook, Apple) using the provider type and ID token.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @Secured(AuthorityConstants.ROLE_DRIVER)
    @PostMapping(ApiRoutes.DriverController.CONNECT_SOCIAL_ACCOUNT)
    public ResponseEntity<ApiResponse<DriverSocialAppDTO>> connectDriverSocialAccount(
            @Valid @RequestBody SocialAccountConnectOrDisconnectRequest request
    ) {
        try {
            DriverSocialAppDTO driverSocialAppDTO = driverService.connectSocialAccount(request);

            ApiResponse<DriverSocialAppDTO> apiResponse = ApiResponse.<DriverSocialAppDTO>builder()
                    .status(DriverStatusDictionary.DRIVER_SOCIAL_ACCOUNT_CONNECT_SUCCESS.getStatusCode())
                    .message(DriverStatusDictionary.DRIVER_SOCIAL_ACCOUNT_CONNECT_SUCCESS.getMessage())
                    .data(driverSocialAppDTO)
                    .meta(MetaData.builder()
                            .timestamp(DateTimeUtils.getIsoTimestamp())
                            .build())
                    .build();

            return ResponseEntity.ok(apiResponse);

        } catch (DriverException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorCode()
            );
        }
    }

    @Operation(
            summary = "Disconnect driver social account",
            description = "Disconnects a previously connected social account (e.g., Google, Facebook, Apple) from the driver's profile.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @Secured(AuthorityConstants.ROLE_DRIVER)
    @PostMapping(ApiRoutes.DriverController.DISCONNECT_SOCIAL_ACCOUNT)
    public ResponseEntity<ApiResponse<Void>> disconnectSocialAccount(
            @RequestParam(name = "provider_name") @NotBlank String socialAuthProviderName) {
        try {
            driverService.disconnectSocialAccount(socialAuthProviderName);

            ApiResponse<Void> apiResponse = ApiResponse.<Void>builder()
                    .status(DriverStatusDictionary.DRIVER_SOCIAL_ACCOUNT_DISCONNECT_SUCCESS.getStatusCode())
                    .message(DriverStatusDictionary.DRIVER_SOCIAL_ACCOUNT_DISCONNECT_SUCCESS.getMessage())
                    .data(null)
                    .meta(MetaData.builder()
                            .timestamp(DateTimeUtils.getIsoTimestamp())
                            .build())
                    .build();

            return ResponseEntity.ok(apiResponse);

        } catch (DriverException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorCode());
        }
    }
}
