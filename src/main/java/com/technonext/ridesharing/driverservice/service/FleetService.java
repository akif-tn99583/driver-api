package com.technonext.ridesharing.driverservice.service;

import com.technonext.fleetservice.grpc.CreateFleetResponse;
import com.technonext.ridesharing.driverservice.client.FleetGrpcClient;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.AuthStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.FleetCreationException;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverResponseDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.FleetOwnerResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.FleetResponseDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.VehicleResponseDTO;
import com.technonext.ridesharing.driverservice.model.enums.FleetOwnerType;
import com.technonext.ridesharing.driverservice.model.enums.ServiceType;
import com.technonext.ridesharing.driverservice.model.enums.VerifyStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
public class FleetService {

    private final FleetGrpcClient fleetGrpcClient;

    public FleetResponseDTO createFleetForDriver(String driverId, String mobileNumber) throws FleetCreationException {
        log.info("Starting fleet creation for driver: {}", driverId);

        try {
            // Call the gRPC client
            CreateFleetResponse grpcFleetResponse = fleetGrpcClient.createFleet(driverId, mobileNumber);

            // Map gRPC response to internal DTO
            FleetResponseDTO fleetResponse = mapToDto(grpcFleetResponse);

            log.info("Fleet created successfully for driver: {}, Fleet PID: {}",
                    driverId, fleetResponse.getPid());

            return fleetResponse;
        } catch (Exception e) {
            throw new FleetCreationException(AuthStatusDictionary.FLEET_CREATION_FAILED.getMessage(), AuthStatusDictionary.FLEET_CREATION_FAILED.getStatusCode());
        }
    }


    private FleetResponseDTO mapToDto(CreateFleetResponse createFleetResponse) {
        if (createFleetResponse == null) return null;

        return FleetResponseDTO.builder()
                .fleetName(createFleetResponse.getFleetName())
                .pid(createFleetResponse.getPid())
                .mobileNumber(createFleetResponse.getMobileNumber())
                .fleetOwner(FleetOwnerResponse.builder()
                        .ownerPid(createFleetResponse.getFleetOwner().getOwnerPid())
                        .ownerName(createFleetResponse.getFleetOwner().getOwnerName())
                        .ownerType(FleetOwnerType.valueOf(createFleetResponse.getFleetOwner().getOwnerType().name()))
                        .build())
                .vehicles(createFleetResponse.getVehiclesList().stream()
                        .map(v -> VehicleResponseDTO.builder()
                                .pid(v.getPid())
                                .serviceType(ServiceType.valueOf(v.getServiceType().name()))
                                .verifyStatus(VerifyStatus.valueOf(v.getVerifyStatus().name()))
                                .build())
                        .collect(Collectors.toList()))
                .drivers(createFleetResponse.getDriversList().stream()
                        .map(d -> DriverResponseDTO.builder()
                                .driverCode(d.getDriverCode())
                                .driverName(d.getDriverName())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }
}
