package com.technonext.ridesharing.driverservice.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.technonext.ridesharing.driverservice.model.dto.internal.DriverAdditionalIdentityDTO;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DriverAdditionalIdentityResponse {

    private String name;

    private DriverAdditionalIdentityDTO currentAdditionalInfo;
    private List<DriverAdditionalIdentityDTO> previousAdditionalInfos;
}