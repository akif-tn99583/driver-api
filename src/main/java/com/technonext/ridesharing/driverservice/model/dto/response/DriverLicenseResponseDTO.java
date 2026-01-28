package com.technonext.ridesharing.driverservice.model.dto.response;

import com.technonext.ridesharing.driverservice.model.enums.LicenseType;
import com.technonext.ridesharing.driverservice.model.enums.response.DocumentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class DriverLicenseResponseDTO {
    private String licenseNumber;
    private LicenseType licenseType;
    private DocumentStatus identityStatus;
    private LocalDate expiryDate;
}
