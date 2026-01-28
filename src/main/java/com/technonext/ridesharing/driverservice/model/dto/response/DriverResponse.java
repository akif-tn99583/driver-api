package com.technonext.ridesharing.driverservice.model.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DriverResponse {

    @JsonProperty("name")
    private String name;

    @JsonProperty("mobile_number")
    private String mobileNumber;

    @JsonProperty("profile_picture_path")
    private String profilePicturePath;

    @JsonProperty("rating")
    private Double rating;

}
