package com.technonext.ridesharing.driverservice.controller;

import com.technonext.ridesharing.driverservice.constant.ApiRoutes;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.DriverVerificationStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.*;
import com.technonext.ridesharing.driverservice.model.dto.request.FinalVerificationRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.IdentityVerificationRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.QuestionnaireResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.ApiResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverAdditionalIdentityResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverIdentityResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverLicenseResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.base.MetaData;
import com.technonext.ridesharing.driverservice.security.constants.AuthorityConstants;
import com.technonext.ridesharing.driverservice.service.*;
import com.technonext.ridesharing.driverservice.model.dto.request.LicenseVerificationRequest;
import com.technonext.ridesharing.driverservice.util.DateTimeUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.technonext.ridesharing.driverservice.constant.ApiRoutes.API_VERSION_V1;

@RestController
@RequestMapping(API_VERSION_V1)
@Tag(name = "Driver Verification Management by `Admin`", description = "API endpoints for managing driver verification `[Admin]`")
@RequiredArgsConstructor
@Log4j2
@Secured({AuthorityConstants.ROLE_ADMIN})
public class DriverVerificationController {

    private final DriverService driverService;
    private final DriverIdentityService driverIdentityService;
    private final DriverLicenseService driverLicenseService;
    private final DriverVerificationService driverVerificationService;
    private final QuestionnaireService questionnaireService;
    public static final String ENTITY_NAME = "DRIVER_VERIFICATION";

    @Operation(
            summary = "Get Driver Identity",
            description = "Returns identity info for a driver by driverId",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Identity found", content = @Content(schema = @Schema(implementation = DriverIdentityResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "Identity not found"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "500", description = "Internal server error"
            )
    })
    @GetMapping(ApiRoutes.DriverController.DRIVER_IDENTITY)
    public ResponseEntity<ApiResponse<DriverIdentityResponse>> getDriverIdentity(@PathVariable String driverId) {
        try {
            DriverIdentityResponse response = driverIdentityService.getDriverIdentities(driverId);
            return ResponseEntity.ok(
                    ApiResponse.<DriverIdentityResponse>builder()
                            .status(DriverVerificationStatusDictionary.DRIVER_IDENTITY_SUCCESS.getStatusCode())
                            .message(DriverVerificationStatusDictionary.DRIVER_IDENTITY_SUCCESS.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (DriverException | DriverIdentityException e) {
            throw new BadRequestAlertException(e.getMessage(), "DRIVER_IDENTITY", e.getErrorCode());
        }
    }

    @Operation(
            summary = "Get Driver License Info",
            description = "Fetch license details of a driver by driverId",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Driver license found",
                    content = @Content(schema = @Schema(implementation = DriverLicenseResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "Driver license not found"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "500", description = "Internal server error"
            )
    })
    @GetMapping(ApiRoutes.DriverController.DRIVER_LICENSE)
    public ResponseEntity<ApiResponse<DriverLicenseResponse>> getDriverLicenses(@PathVariable String driverId) {
        try {
            DriverLicenseResponse response = driverLicenseService.getDriverLicenses(driverId);
            return ResponseEntity.ok(
                    ApiResponse.<DriverLicenseResponse>builder()
                            .status(DriverVerificationStatusDictionary.DRIVER_LICENSE_SUCCESS.getStatusCode())
                            .message(DriverVerificationStatusDictionary.DRIVER_LICENSE_SUCCESS.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (DriverException | DriverLicenseException e) {
            throw new BadRequestAlertException(e.getMessage(), "DRIVER_LICENSE", e.getErrorCode());
        }
    }

    @Operation(
            summary = "Get Driver Additional Identity",
            description = "Returns additional identity info for a driver by driverId",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200", description = "Additional identity found", content = @Content(schema = @Schema(implementation = DriverAdditionalIdentityResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404", description = "Additional identity not found"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "500", description = "Internal server error"
            )
    })
    @GetMapping(ApiRoutes.DriverController.DRIVER_ADDITIONAL_INFO)
    public ResponseEntity<ApiResponse<DriverAdditionalIdentityResponse>> getDriverAdditionalIdentity(@PathVariable String driverId) {

        try {
            DriverAdditionalIdentityResponse response = driverIdentityService.getDriverAdditionalIdentities(driverId);
            return ResponseEntity.ok(
                    ApiResponse.<DriverAdditionalIdentityResponse>builder()
                            .status(DriverVerificationStatusDictionary.DRIVER_ADD_IDENTITY_SUCCESS.getStatusCode())
                            .message(DriverVerificationStatusDictionary.DRIVER_ADD_IDENTITY_SUCCESS.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (DriverException | DriverIdentityException e) {
            throw new BadRequestAlertException(e.getMessage(), "DRIVER_ADDITIONAL_IDENTITY", e.getErrorCode());
        }
    }

    @Operation(summary = "Verify Driver Identity",
            description = "Verifies driver identity documents",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Verification status updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Identity not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PatchMapping(ApiRoutes.DriverVerificationController.VERIFY_DRIVER_IDENTITY)
    public ResponseEntity<ApiResponse<Void>> verifyIdentity(
            @Valid @RequestBody IdentityVerificationRequest request) {
        try {
            driverIdentityService.verifyIdentity(request);
            return ResponseEntity.ok(ApiResponse.<Void>builder()
                    .status(DriverVerificationStatusDictionary.DRIVER_IDENTITY_VERIFICATION_SUCCESS.getStatusCode())
                    .message(DriverVerificationStatusDictionary.DRIVER_IDENTITY_VERIFICATION_SUCCESS.getMessage())
                    .meta(MetaData.builder()
                            .timestamp(DateTimeUtils.getIsoTimestamp())
                            .build())
                    .build());
        } catch (DriverException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorCode());
        }
    }

    @Operation(
            summary = "Verify Driver License",
            description = "Verifies driver license documents",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Verification status updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "License not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PatchMapping(ApiRoutes.DriverVerificationController.VERIFY_DRIVER_LICENSE)
    public ResponseEntity<ApiResponse<Void>> verifyDriverLicense(
            @Valid @RequestBody LicenseVerificationRequest request) {
        try {
            driverLicenseService.verifyLicense(request);
            return ResponseEntity.ok(ApiResponse.<Void>builder()
                    .status(DriverVerificationStatusDictionary.DRIVER_LICENSE_VERIFICATION_SUCCESS.getStatusCode())
                    .message(DriverVerificationStatusDictionary.DRIVER_LICENSE_VERIFICATION_SUCCESS.getMessage())
                    .meta(MetaData.builder()
                            .timestamp(DateTimeUtils.getIsoTimestamp())
                            .build())
                    .build());
        } catch (DriverException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorCode());
        }
    }

    @Operation(summary = "Verify Driver Additional Identity",
            description = "Verifies driver's additional identity documents",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Verification status updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Additional identity not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PatchMapping(ApiRoutes.DriverVerificationController.VERIFY_DRIVER_ADDITIONAL_IDENTITY)
    public ResponseEntity<ApiResponse<Void>> verifyDriverAdditionalIdentity(
            @Valid @RequestBody IdentityVerificationRequest request) {
        try {
            driverIdentityService.verifyAdditionalIdentity(request);
            return ResponseEntity.ok(ApiResponse.<Void>builder()
                    .status(DriverVerificationStatusDictionary.DRIVER_ADD_IDENTITY_VERIFICATION_SUCCESS.getStatusCode())
                    .message(DriverVerificationStatusDictionary.DRIVER_ADD_IDENTITY_VERIFICATION_SUCCESS.getMessage())
                    .meta(MetaData.builder()
                            .timestamp(DateTimeUtils.getIsoTimestamp())
                            .build())
                    .build());
        } catch (DriverException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorCode());
        }
    }

    @Operation(
            summary = "Driver final verification",
            description = "Approves a driver once all documents are verified.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Driver successfully verified"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "One or more required documents are not yet verified"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Driver or required documents not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(ApiRoutes.DriverVerificationController.DRIVER_FINAL_VERIFICATION)
    public ResponseEntity<ApiResponse<Void>> finalVerification(@RequestBody @Valid FinalVerificationRequest request) throws DriverException {
        try {
            driverVerificationService.finalVerifyDriver(request);
            return ResponseEntity.ok(ApiResponse.<Void>builder()
                    .status(DriverVerificationStatusDictionary.DRIVER_FINAL_VERIFICATION_SUCCESS.getStatusCode())
                    .message(DriverVerificationStatusDictionary.DRIVER_FINAL_VERIFICATION_SUCCESS.getMessage())
                    .meta(MetaData.builder()
                            .timestamp(DateTimeUtils.getIsoTimestamp())
                            .build())
                    .build());
        } catch (DriverException | DriverIdentityException | DriverLicenseException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorCode());
        }
    }

    @Operation(
            summary = "Get driver verification questionnaire",
            description = "Retrieves all questionnaire sections and questions (Identity, License, Additional Info, Overall) for driver verification.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Questionnaire retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "No questionnaire found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(ApiRoutes.DriverVerificationController.VERIFICATION_QUESTIONNAIRE)
    public ResponseEntity<ApiResponse<List<QuestionnaireResponse>>> getAllQuestionnaire() {
        try {
            List<QuestionnaireResponse> grouped = questionnaireService.getAllQuestionnaireGrouped();

            if (grouped == null || grouped.isEmpty()) {
                throw new QuestionnaireException(
                        DriverVerificationStatusDictionary.QUESTIONNAIRE_NOT_FOUND.getMessage(),
                        DriverVerificationStatusDictionary.QUESTIONNAIRE_NOT_FOUND.getStatusCode()
                );
            }

            return ResponseEntity.ok(ApiResponse.<List<QuestionnaireResponse>>builder()
                    .status(DriverVerificationStatusDictionary.QUESTIONNAIRE_FETCH_SUCCESS.getStatusCode())
                    .message(DriverVerificationStatusDictionary.QUESTIONNAIRE_FETCH_SUCCESS.getMessage())
                    .data(grouped)
                    .meta(MetaData.builder()
                            .timestamp(DateTimeUtils.getIsoTimestamp())
                            .build())
                    .build());

        } catch (Exception e) {
            throw new BadRequestAlertException(
                    DriverVerificationStatusDictionary.QUESTIONNAIRE_FETCH_FAILED.getMessage(),
                    ENTITY_NAME,
                    DriverVerificationStatusDictionary.QUESTIONNAIRE_FETCH_FAILED.getStatusCode()
            );
        }
    }

}