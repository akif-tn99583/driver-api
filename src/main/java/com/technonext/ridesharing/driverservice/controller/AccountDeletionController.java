package com.technonext.ridesharing.driverservice.controller;

import com.technonext.ridesharing.driverservice.constant.ApiRoutes;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.DriverStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.model.dto.response.ApiResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.DeletionEligibilityResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.DeletionReasonDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.base.MetaData;
import com.technonext.ridesharing.driverservice.security.constants.AuthorityConstants;
import com.technonext.ridesharing.driverservice.service.AccountDeletionService;
import com.technonext.ridesharing.driverservice.util.DateTimeUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.technonext.ridesharing.driverservice.constant.ApiRoutes.API_VERSION_V1;

@RestController
@RequestMapping(API_VERSION_V1)
@Tag(name = "Driver Account Deletion Management", description = "API endpoints for deleting driver accounts")
@RequiredArgsConstructor
@Log4j2
@Secured({AuthorityConstants.ROLE_DRIVER})
public class AccountDeletionController {

    private final AccountDeletionService accountDeletionService;

    @Operation(
            summary = "Determine if a driver is eligible to delete their account",
            description = "Evaluates all deletion prerequisites including active trips, scheduled trips, outstanding dues, wallet balance, and suspension status. Returns detailed reasons if the account cannot be deleted. Used when the driver initiates the deletion workflow."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Deletion conditions checked successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = DeletionEligibilityResponse.class)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Bad request - Driver exception"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing authentication token")
    })
    @GetMapping(
            value = ApiRoutes.DriverAccountDeletionController.DELETION_ELIGIBILITY,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<DeletionEligibilityResponse>> checkDeletionEligibility() throws DriverException {
        DeletionEligibilityResponse response = accountDeletionService.checkDeletionEligibility();

        return ResponseEntity.ok(ApiResponse.<DeletionEligibilityResponse>builder()
                .status(DriverStatusDictionary.DELETION_CONDITIONS_CHECKED.getStatusCode())
                .message(DriverStatusDictionary.DELETION_CONDITIONS_CHECKED.getMessage())
                .data(response)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }

    @Operation(
            summary = "Retrieve the list of selectable account deletion reasons for drivers",
            description = "Provides a predefined list of reasons drivers can select when submitting an account deletion request. Each reason includes an id and display label. Supports UX flows and allows the platform to analyze deletion trends."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Deletion reason list retrieved successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = DeletionReasonDTO.class))
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing authentication token")
    })
    @GetMapping(
            value = ApiRoutes.DriverAccountDeletionController.DELETION_REASONS,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ApiResponse<List<DeletionReasonDTO>>> getDeletionReasonQuestions() {

        List<DeletionReasonDTO> reasonDTOS = accountDeletionService.getDeletionReasons();

        return ResponseEntity.ok(ApiResponse.<List<DeletionReasonDTO>>builder()
                .status(DriverStatusDictionary.DELETION_REASONS_RETRIEVED.getStatusCode())
                .message(DriverStatusDictionary.DELETION_REASONS_RETRIEVED.getMessage())
                .data(reasonDTOS)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build());
    }
}

