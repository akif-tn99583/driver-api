package com.technonext.ridesharing.driverservice.model.dto.response;

import com.technonext.ridesharing.driverservice.model.enums.IdentityType;
import com.technonext.ridesharing.driverservice.model.enums.RelationType;
import com.technonext.ridesharing.driverservice.model.enums.response.DocumentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class DriverAdditionalIdentityResponseDTO {
    private String identityNumber;
    private IdentityType identityType;
    private DocumentStatus identityStatus;
    private LocalDate expiryDate;
    private RelationType relationType;
}
