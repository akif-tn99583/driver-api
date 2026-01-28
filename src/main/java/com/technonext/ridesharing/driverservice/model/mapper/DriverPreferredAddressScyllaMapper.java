package com.technonext.ridesharing.driverservice.model.mapper;

import com.technonext.ridesharing.driverservice.model.dto.request.SetDriverPreferredAddressRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.PreferredAddressResponse;
import com.technonext.ridesharing.driverservice.model.entity.scylla.DriverPreferredAddressScylla;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.LocalDateTime;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface DriverPreferredAddressScyllaMapper {

    @Mapping(target = "driverId", source = "driverId")
    @Mapping(target = "id", expression = "java(java.util.UUID.randomUUID())")
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    DriverPreferredAddressScylla toEntity(SetDriverPreferredAddressRequest request, String driverId);

    @Mapping(target = "id", source = "id", qualifiedByName = "uuidToLong")
    @Mapping(target = "driverId", source = "driverId")
    PreferredAddressResponse toResponse(DriverPreferredAddressScylla entity);

    @Named("uuidToLong")
    default Long uuidToLong(UUID uuid) {
        return uuid != null ? uuid.getMostSignificantBits() & Long.MAX_VALUE : null;
    }
}
