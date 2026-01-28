package com.technonext.ridesharing.driverservice.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.technonext.ridesharing.driverservice.model.dto.internal.DriverLicenseDTO;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DriverLicenseResponse {

    private String name;

    private DriverLicenseDTO currentLicense;
    private List<DriverLicenseDTO> previousLicenses;
}

