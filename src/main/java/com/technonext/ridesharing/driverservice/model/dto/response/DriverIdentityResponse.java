package com.technonext.ridesharing.driverservice.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.technonext.ridesharing.driverservice.model.dto.internal.DriverIdentityDTO;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DriverIdentityResponse {

    private String name;

    private DriverIdentityDTO currentIdentity;
    private List<DriverIdentityDTO> previousIdentities;
}