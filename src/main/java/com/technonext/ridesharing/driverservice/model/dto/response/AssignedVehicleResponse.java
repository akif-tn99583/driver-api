package com.technonext.ridesharing.driverservice.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AssignedVehicleResponse {

    @JsonProperty("service_type")
    private String serviceType;

    @JsonProperty("service_option")
    private String serviceOption;

    private String name;

    private String model;

    private String brand;

    private Integer year;

    private String color;

    @JsonProperty("number_plate")
    private String numberPlate;
}
