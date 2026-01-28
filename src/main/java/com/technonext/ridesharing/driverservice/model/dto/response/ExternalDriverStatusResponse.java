package com.technonext.ridesharing.driverservice.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExternalDriverStatusResponse {

    private String status;
    private String message;
    private ExternalDriverStatusData data;
    private ExternalMetaData meta;

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ExternalDriverStatusData {
        @JsonProperty("driver_id")
        private String driverId;

        @JsonProperty("driver_name")
        private String driverName;

        @JsonProperty("service_type")
        private String serviceType;

        @JsonProperty("service_option")
        private String serviceOption;

        @JsonProperty("assigned_vehicle")
        private ExternalAssignedVehicle assignedVehicle;

        @JsonProperty("last_online_time")
        private String lastOnlineTime;

        @JsonProperty("idle_time")
        private String idleTime;
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ExternalAssignedVehicle {
        @JsonProperty("vehicle_details")
        private ExternalVehicleDetails vehicleDetails;

        @JsonProperty("vehicle_registration_details")
        private ExternalVehicleRegistrationDetails vehicleRegistrationDetails;
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ExternalVehicleDetails {
        private String brand;
        private String model;
        private String year;
        private String color;
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ExternalVehicleRegistrationDetails {
        @JsonProperty("plate_number")
        private String plateNumber;

        @JsonProperty("metro_name")
        private String metroName;

        @JsonProperty("class_letter_name")
        private String classLetterName;
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ExternalMetaData {
        private String timestamp;
        @JsonProperty("trace_id")
        private String traceId;
        @JsonProperty("api_version")
        private String apiVersion;
        @JsonProperty("request_id")
        private String requestId;
        private String environment;
        private String region;
        @JsonProperty("client_ip")
        private String clientIp;
    }
}
