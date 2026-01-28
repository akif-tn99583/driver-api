package com.technonext.ridesharing.driverservice.client;

import com.technonext.ridesharing.driverservice.config.FeignConfig;
import com.technonext.ridesharing.driverservice.model.dto.response.ExternalDriverStatusResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
    name = "fleet-service",
    url = "${feign.client.fleet}",
    configuration = {FeignConfig.class}
)
public interface FleetClient {

    @GetMapping("/api/v1/driver-vehicle/details/driver-pid/{driverPid}")
    ExternalDriverStatusResponse getDriverVehicleDetailsByPid(
        @PathVariable("driverPid") String driverPid
    );
}
