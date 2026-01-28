package com.technonext.ridesharing.driverservice.client;

import com.technonext.fleetservice.grpc.CreateFleetResponse;
import com.technonext.fleetservice.grpc.FleetCreateRequest;
import com.technonext.fleetservice.grpc.FleetServiceGrpc;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.AuthStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.FleetCreationException;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Log4j2
public class FleetGrpcClient {

    private final FleetServiceGrpc.FleetServiceBlockingStub fleetServiceStub;

    public CreateFleetResponse createFleet(String driverId, String mobileNumber) throws FleetCreationException {
        // Build gRPC request
        FleetCreateRequest request = FleetCreateRequest.newBuilder()
                .setDriverId(driverId)
                .setMobileNumber(mobileNumber)
                .build();

        log.info("Calling FleetService gRPC API for driver: {}", driverId);

        try {
            // Call gRPC and return response directly
            return fleetServiceStub.createFleet(request);

        } catch (StatusRuntimeException e) {
            log.warn("gRPC call to FleetService failed for driver {}: {}", driverId, e.getMessage(), e);
            throw new FleetCreationException(AuthStatusDictionary.FLEET_CREATION_FAILED.getMessage(), AuthStatusDictionary.FLEET_CREATION_FAILED.getStatusCode());
        }
    }
}
