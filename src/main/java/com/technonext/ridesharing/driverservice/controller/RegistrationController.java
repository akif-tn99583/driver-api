package com.technonext.ridesharing.driverservice.controller;

import com.technonext.ridesharing.driverservice.annotation.ValidMobileNumber;
import com.technonext.ridesharing.driverservice.constant.ApiRoutes;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.RegistrationStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.exception.PayoutDestinationException;
import com.technonext.ridesharing.driverservice.model.dto.request.DriverLicenseRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.PayoutDestinationRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.RegistrationRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.DriverAdditionalIdentityRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.RegistrationStepUpdateResponse;
import com.technonext.ridesharing.driverservice.model.enums.FileType;
import com.technonext.ridesharing.driverservice.model.enums.IdentityType;
import com.technonext.ridesharing.driverservice.model.enums.LicenseType;
import com.technonext.ridesharing.driverservice.model.enums.RelationType;
import com.technonext.ridesharing.driverservice.exception.BadRequestAlertException;
import com.technonext.ridesharing.driverservice.exception.RegistrationException;
import com.technonext.ridesharing.driverservice.model.dto.request.DriverIdentityRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.ApiResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverRegistrationDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.base.MetaData;
import com.technonext.ridesharing.driverservice.security.constants.AuthorityConstants;
import com.technonext.ridesharing.driverservice.service.RegistrationService;

import com.technonext.ridesharing.driverservice.util.DateTimeUtils;
import com.technonext.ridesharing.driverservice.annotation.ValidFile;
import com.technonext.ridesharing.driverservice.annotation.ValidName;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

import static com.technonext.ridesharing.driverservice.constant.ApiRoutes.*;

@RestController
@RequestMapping(API_VERSION_V1)
@RequiredArgsConstructor
@Tag(name = "Driver Registration Management", description = "API endpoints to manage a driver's registration")
@Log4j2
@Secured({AuthorityConstants.ROLE_DRIVER})
public class RegistrationController {

    public static final String ENTITY_NAME = "REGISTRATION";

    private final RegistrationService registrationService;

    @Operation(summary = "Start driver registration", description = "Initiates a new driver registration process with steps.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Driver registration started successfully",
                    content = @Content(mediaType = "application/json")),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input",
                    content = @Content(mediaType = "application/json")),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json"))
    })

    @PostMapping(ApiRoutes.RegistrationController.START)
    public ResponseEntity<ApiResponse<DriverRegistrationDTO>> startRegistration(@Valid @RequestBody RegistrationRequest registrationRequest) {
        log.info("REST request to start driver registration");
        try {
            DriverRegistrationDTO driverRegistrationDTO = registrationService.startRegistration(registrationRequest);

            return ResponseEntity.ok(ApiResponse.<DriverRegistrationDTO>builder()
                    .status(RegistrationStatusDictionary.REGISTRATION_START_SUCCESS.getStatusCode())
                    .message(RegistrationStatusDictionary.REGISTRATION_START_SUCCESS.getMessage())
                    .data(driverRegistrationDTO)
                    .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                    .build());

        } catch (RegistrationException ex) {
            log.warn("Registration error: {} (code: {})", ex.getMessage(), ex.getErrorCode());
            throw new BadRequestAlertException(ex.getMessage(), ENTITY_NAME, ex.getErrorCode());
        }
    }

    @Operation(summary = "Driver profile picture upload API")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Driver's profile picture successfully",
                    content = @Content(mediaType = "application/json")),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input",
                    content = @Content(mediaType = "application/json")),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json"))
    })

    @PostMapping(
            value = ApiRoutes.RegistrationController.PROFILE_PICTURE,
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ApiResponse<Void>> uploadProfilePicture(
            @RequestParam("profile_image")
            @ValidFile(
                    allowedTypes = {FileType.JPG, FileType.PNG, FileType.HEIC, FileType.HEIF},
                    maxSizeBytes = 5 * 1024 * 1024
            )
            MultipartFile file
    ) {
        try {
            registrationService.uploadProfilePicture(file);

            return ResponseEntity.ok(
                    ApiResponse.<Void>builder()
                            .status(RegistrationStatusDictionary.PROFILE_PICTURE_UPLOAD_SUCCESS.getStatusCode())
                            .message(RegistrationStatusDictionary.PROFILE_PICTURE_UPLOAD_SUCCESS.getMessage())
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp()) // Consistent timestamp format
                                    .build())
                            .build()
            );
        } catch (RegistrationException | DriverException ex) {
            throw new BadRequestAlertException(ex.getMessage(), ENTITY_NAME, ex.getErrorCode());
        }

    }

    @Operation(summary = "Driver identity info update")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Driver's identity updated",
                    content = @Content(mediaType = "application/json")),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input",
                    content = @Content(mediaType = "application/json")),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json"))
    })

    @PostMapping(
            value = ApiRoutes.RegistrationController.IDENTITY,
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<Void>> storeIdentityInfo(
            @RequestParam("name") @ValidName String name,
            @RequestParam("identity_number") @NotBlank String identityNumber,
            @RequestParam(value = "identity_type") IdentityType identityType,
            @RequestParam(name = "referral_code", required = false) String referralCode,
            @RequestParam("identity_front_image")
            @ValidFile(
                    allowedTypes = {FileType.JPG, FileType.PNG, FileType.HEIC, FileType.HEIF},
                    maxSizeBytes = 5 * 1024 * 1024
            )
            MultipartFile identityFrontImage,

            @RequestParam(name = "identity_back_image", required = false)
            @ValidFile(
                    allowedTypes = {FileType.JPG, FileType.PNG, FileType.HEIC, FileType.HEIF},
                    maxSizeBytes = 5 * 1024 * 1024,
                    required = false
            )
            MultipartFile identityBackImage
    ) {
        try {
            // Manually build the DTO
            DriverIdentityRequest request = DriverIdentityRequest.builder()
                    .name(name)
                    .identityNumber(identityNumber)
                    .identityType(identityType)
                    .referralCode(referralCode)
                    .build();

            registrationService.storeIdentityInfo(request, identityFrontImage, identityBackImage);

            return ResponseEntity.ok(
                    ApiResponse.<Void>builder()
                            .status(RegistrationStatusDictionary.IDENTITY_INFO_UPLOAD_SUCCESS.getStatusCode())
                            .message(RegistrationStatusDictionary.IDENTITY_INFO_UPLOAD_SUCCESS.getMessage())
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (Exception ex) {
            throw new BadRequestAlertException(ex.getMessage(), ENTITY_NAME, "AC");
        }
    }

    @Operation(summary = "Driver documents (License) info update")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Driver's documents updated",
                    content = @Content(mediaType = "application/json")),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input",
                    content = @Content(mediaType = "application/json")),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json"))
    })
    @PostMapping(
            value = ApiRoutes.RegistrationController.DOCUMENTS,
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<Void>> storeLicenseInfo(
            @RequestParam("license_number") @NotBlank String licenseNumber,
            @RequestParam(value = "license_type") LicenseType licenseType,
            @RequestParam(name = "expiry_date") @DateTimeFormat(pattern = "yyyy-MM-dd")
            @Schema(description = "License expiry date in ISO format (yyyy-MM-dd)", type = "string", example = "2025-12-31", format = "date")
            LocalDate expiryDate,

            @RequestParam("license_front_image")
            @ValidFile(
                    allowedTypes = {FileType.JPG, FileType.PNG, FileType.HEIC, FileType.HEIF},
                    maxSizeBytes = 5 * 1024 * 1024
            )
            MultipartFile licenseFrontImage,
            @RequestParam(name = "license_back_image", required = false)
            @ValidFile(
                    allowedTypes = {FileType.JPG, FileType.PNG, FileType.HEIC, FileType.HEIF},
                    maxSizeBytes = 5 * 1024 * 1024,
                    required = false
            )
            MultipartFile licenseBackImage
    ) {
        try {
            // Manually build the DTO
            DriverLicenseRequest request = DriverLicenseRequest.builder()
                    .licenseType(licenseType)
                    .licenseNumber(licenseNumber)
                    .expiryDate(expiryDate)
                    .build();

            registrationService.storeLicenseInfo(request, licenseFrontImage, licenseBackImage);

            return ResponseEntity.ok(
                    ApiResponse.<Void>builder()
                            .status(RegistrationStatusDictionary.LICENSE_DOCUMENT_SUBMITTED_SUCCESS.getStatusCode())
                            .message(RegistrationStatusDictionary.LICENSE_DOCUMENT_SUBMITTED_SUCCESS.getMessage())
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (Exception ex) {
            throw new BadRequestAlertException(ex.getMessage(), ENTITY_NAME, "AC");
        }
    }

    @Operation(summary = "Driver additional info update")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Driver's documents updated",
                    content = @Content(mediaType = "application/json")),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input",
                    content = @Content(mediaType = "application/json")),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json"))
    })
    @PostMapping(
            value = ApiRoutes.RegistrationController.ADDITIONAL_INFO,
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<Void>> storeAdditionalInfo(

            @RequestParam("name") @ValidName String name,
            @RequestParam("identity_number") @NotBlank String identityNumber,
            @RequestParam(value = "identity_type") IdentityType identityType,
            @RequestParam(name = "relation_type") RelationType relationType,
            @RequestParam(name = "mobile_number") @ValidMobileNumber String mobileNumber,
            @RequestParam("identity_front_image")
            @ValidFile(
                    allowedTypes = {FileType.JPG, FileType.PNG, FileType.HEIC, FileType.HEIF},
                    maxSizeBytes = 5 * 1024 * 1024
            )
            MultipartFile identityFrontImage,

            @RequestParam(name = "identity_back_image", required = false)
            @ValidFile(
                    allowedTypes = {FileType.JPG, FileType.PNG, FileType.HEIC, FileType.HEIF},
                    maxSizeBytes = 5 * 1024 * 1024,
                    required = false
            )
            MultipartFile identityBackImage
    ) {
        try {
            DriverAdditionalIdentityRequest request = DriverAdditionalIdentityRequest.builder()
                    .name(name)
                    .identityNumber(identityNumber)
                    .identityType(identityType)
                    .relationType(relationType)
                    .phoneNumber(mobileNumber)
                    .build();

            registrationService.storeAdditionalIdentityInfo(request, identityFrontImage, identityBackImage);

            return ResponseEntity.ok(
                    ApiResponse.<Void>builder()
                            .status(RegistrationStatusDictionary.ADDITIONAL_IDENTITY_INFO_UPLOAD_SUCCESS.getStatusCode())
                            .message(RegistrationStatusDictionary.ADDITIONAL_IDENTITY_INFO_UPLOAD_SUCCESS.getMessage())
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (RegistrationException | DriverException ex) {
            throw new BadRequestAlertException(ex.getMessage(), ENTITY_NAME, ex.getErrorCode());
        }
    }


    @PatchMapping(
            value = ApiRoutes.RegistrationController.STEP_UPDATE_BY_STEP_ORDER,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<RegistrationStepUpdateResponse>> updateStepByStepOrder(@PathVariable("stepOrder") int stepOrder) {
        try {
            RegistrationStepUpdateResponse registrationStepUpdateResponse = registrationService.updateRegistrationStep(stepOrder);

            boolean newlyCompleted = registrationStepUpdateResponse.isNewlyCompleted();

            String message = newlyCompleted
                    ? RegistrationStatusDictionary.STEP_UPDATED.getMessage()
                    : RegistrationStatusDictionary.REGISTRATION_STEP_ALREADY_UPDATED.getMessage();

            String status = newlyCompleted
                    ? RegistrationStatusDictionary.STEP_UPDATED.getStatusCode()
                    : RegistrationStatusDictionary.REGISTRATION_STEP_ALREADY_UPDATED.getStatusCode();

            return ResponseEntity.ok(
                    ApiResponse.<RegistrationStepUpdateResponse>builder()
                            .status(status)
                            .message(message)
                            .data(registrationStepUpdateResponse)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );

        } catch (RegistrationException | DriverException ex) {
            throw new BadRequestAlertException(ex.getMessage(), ENTITY_NAME, ex.getErrorCode());
        }
    }

    @PostMapping(
            value = ApiRoutes.RegistrationController.PAYOUT_DESTINATION,
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<Void>> addPayoutDestination(
            @Valid @RequestBody PayoutDestinationRequest request) {
        try {
            registrationService.addPayoutDestination(request);

            return ResponseEntity.ok(
                    ApiResponse.<Void>builder()
                            .status(RegistrationStatusDictionary.PAYMENT_METHOD_UPDATE_SUCCESS.getStatusCode())
                            .message(RegistrationStatusDictionary.PAYMENT_METHOD_UPDATE_SUCCESS.getMessage())
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (PayoutDestinationException ex) {
            throw new BadRequestAlertException(ex.getMessage(), ENTITY_NAME, ex.getErrorCode());
        }
    }
}
