package com.technonext.ridesharing.driverservice.model.mapper;

import com.technonext.ridesharing.driverservice.model.dto.internal.AddressDTO;
import com.technonext.ridesharing.driverservice.model.dto.request.CreateAddressRequest;
import com.technonext.ridesharing.driverservice.model.entity.Address;
import com.technonext.ridesharing.driverservice.model.entity.AddressType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.util.StringUtils;

@Mapper(componentModel = "spring")
public interface AddressMapper {

    AddressDTO toAddressDTO(Address address);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "driverId", source = "driverId")
    @Mapping(target = "displayName", expression = "java(resolveDisplayName(request, addressType))")
    @Mapping(target = "addressType", source = "addressType")
    @Mapping(target = "active", constant = "true")
    Address toEntity(CreateAddressRequest request, String driverId, AddressType addressType);


    // Determines display name based on business priority
    default String resolveDisplayName(CreateAddressRequest request, AddressType addressType) {
        // Priority 1: Use address type display name if configured
        if (addressType.isUseTypeAsDisplayName() && StringUtils.hasText(addressType.getDisplayName())) {
            return addressType.getDisplayName();
        }

        // Priority 2: Use user-provided custom display name
        if (StringUtils.hasText(request.getDisplayName())) {
            return request.getDisplayName();
        }

        // Priority 3: Fallback to a short name from the geocode
        return extractShortNameFromGeocode(request.getGeocodeName());
    }


    // Extracts the first part of geocode (before comma)
    default String extractShortNameFromGeocode(String geocodeName) {
        if (!StringUtils.hasText(geocodeName)) {
            return "Unknown Location";
        }
        String[] parts = geocodeName.split(",");
        return parts[0].trim();
    }

    // 🔄 Used to update existing entity in-place
    @Mapping(target = "addressType", ignore = true)
    // <-- Ignore since it's already set manually AddressServiceImpl
    void updateAddressFromDTO(CreateAddressRequest request, @MappingTarget Address address);

}
