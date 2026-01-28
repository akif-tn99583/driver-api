package com.technonext.ridesharing.driverservice.controller;

import com.technonext.ridesharing.driverservice.constant.ApiRoutes;
import com.technonext.ridesharing.driverservice.model.dto.request.referral.ReferralShareSmsRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.ApiResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.referral.ReferralShareSmsResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.referral.ReferralSummaryResponse;
import com.technonext.ridesharing.driverservice.security.constants.AuthorityConstants;
import com.technonext.ridesharing.driverservice.service.ReferralService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import static com.technonext.ridesharing.driverservice.constant.ApiRoutes.API_VERSION_V1;

@RestController
@RequestMapping(API_VERSION_V1)
@RequiredArgsConstructor
@Tag(name = "Referral Management", description = "API endpoints for referral program")
@Secured({AuthorityConstants.ROLE_DRIVER, AuthorityConstants.ROLE_ADMIN})
public class ReferralController {

    private final ReferralService referralService;

    @Operation(summary = "Referral summary for authenticated referrer")
    @GetMapping(ApiRoutes.ReferralController.SUMMARY)
    public ResponseEntity<ApiResponse<ReferralSummaryResponse>> getSummary() {
        ApiResponse<ReferralSummaryResponse> response = referralService.getSummary();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Generate deep link and SMS body for sharing referral code")
    @PostMapping(ApiRoutes.ReferralController.SHARE_SMS_LINK)
    public ResponseEntity<ApiResponse<ReferralShareSmsResponse>> shareSmsLink(
            @Valid @RequestBody ReferralShareSmsRequest request) {
        ApiResponse<ReferralShareSmsResponse> response = referralService.shareSmsLink(request);
        return ResponseEntity.ok(response);
    }
}