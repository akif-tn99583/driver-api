package com.technonext.ridesharing.driverservice.model.mapper;

import com.technonext.ridesharing.driverservice.model.dto.internal.PayoutDestinationDTO;
import com.technonext.ridesharing.driverservice.model.entity.PayoutDestination;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PayoutDestinationMapper {
    @Mapping(source = "pid", target = "destinationId")
    PayoutDestinationDTO toDTO(PayoutDestination payoutDestination);
}
