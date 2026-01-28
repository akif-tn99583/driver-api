package com.technonext.ridesharing.driverservice.model.dto.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.ridesharing.driverservice.model.enums.TripStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TripEndEvent {
    @NotBlank(message = "Trip ID cannot be blank")
    @JsonProperty("trip_id")
    private String tripId;

    @NotBlank(message = "User ID cannot be blank")
    @JsonProperty("user_id")
    private String userId;

    @NotBlank(message = "Driver ID cannot be blank")
    @JsonProperty("paired_driver_id")
    private String pairedDriverId;

    @JsonProperty("status")
    private TripStatus status;

    @JsonProperty("eta")
    private ETA eta;

    @JsonProperty("fare")
    private Fare fare;

    @JsonProperty("paired_at")
    private Instant pairedAt;

    @JsonProperty("arrived_at")
    private Instant arrivedAt;

    @JsonProperty("started_at")
    private Instant startedAt;

    @JsonProperty("end_at")
    private Instant endAt;

    // ======================= Nested Classes =======================

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ETA {

        @JsonProperty("pick_up_eta")
        private Integer pickUpEta;

        @JsonProperty("final_pick_up_eta")
        private Integer finalPickUpEta;

        @JsonProperty("drop_off_eta")
        private Integer dropOffEta;

        @JsonProperty("final_drop_off_eta")
        private Integer finalDropOffEta;

        @JsonProperty("pick_up_distance")
        private Double pickUpDistance;

        @JsonProperty("final_pick_up_distance")
        private Double finalPickUpDistance;

        @JsonProperty("drop_off_distance")
        private Double dropOffDistance;

        @JsonProperty("final_drop_off_distance")
        private Double finalDropOffDistance;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Fare {

        @JsonProperty("actual_suggested_fare")
        private Double actualSuggestedFare;

        @JsonProperty("suggested_fare")
        private Double suggestedFare;

        @JsonProperty("final_fare")
        private Double finalFare;

        @JsonProperty("max_fare")
        private Double maxFare;

        @JsonProperty("min_fare")
        private Double minFare;

        @JsonProperty("currency")
        private String currency;
    }
}

