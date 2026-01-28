package com.technonext.ridesharing.driverservice.model.mapper;

import com.technonext.ridesharing.driverservice.model.dto.internal.GeographicRegionDTO;
import com.technonext.ridesharing.driverservice.model.entity.GeographicRegion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface GeographicRegionMapper {
    @Mapping(source = "pid", target = "regionId")
    GeographicRegionDTO toDTO(GeographicRegion geographicRegion);
}
