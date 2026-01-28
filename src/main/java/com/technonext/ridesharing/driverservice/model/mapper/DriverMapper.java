package com.technonext.ridesharing.driverservice.model.mapper;

import com.technonext.ridesharing.driverservice.constant.AppConstants;
import com.technonext.ridesharing.driverservice.model.dto.internal.DriverDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverAdditionalIdentityResponseDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverIdentityResponseDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverLicenseResponseDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverResponse;
import com.technonext.ridesharing.driverservice.model.entity.Driver;
import com.technonext.ridesharing.driverservice.model.entity.DriverAdditionalIdentity;
import com.technonext.ridesharing.driverservice.model.entity.DriverIdentity;
import com.technonext.ridesharing.driverservice.model.entity.DriverLicense;
import com.technonext.ridesharing.driverservice.model.enums.VerificationStatus;
import com.technonext.ridesharing.driverservice.model.enums.response.DocumentStatus;
import org.mapstruct.*;

import java.time.LocalDate;

@Mapper(componentModel = "spring")
public interface DriverMapper {

    @Mapping(source = "pid", target = "driverId")
    @Mapping(target = "accountStatus", ignore = true)
    @Mapping(target = "name", source = "fullName")
    DriverDTO toDriverDto(Driver driver);

    /**
     * Updates an existing Driver entity with values from a DriverDTO
     * Ignores the driverId field to prevent ID changes during updates
     *
     * @param driverDTO the source DTO with updated values
     * @param driver the target entity to update
     * @return the updated Driver entity
     */
    @Mapping(target = "pid", ignore = true) // prevent overwriting business ID
    @Mapping(target = "id", ignore = true)  // prevent overwriting DB PK
    @Mapping(target = "accountStatus", ignore = true)
    @Mapping(target = "fullName", source = "name")
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Driver updateDriverFromDTO(DriverDTO driverDTO, @MappingTarget Driver driver);

    @Mapping(target = "name", source = "driver.fullName")
    @Mapping(target = "profilePicturePath", source = "profilePictureUrl")
    DriverResponse toResponse(Driver driver, String profilePictureUrl);


    /**
     * Maps {@link DriverIdentity} entity to DTO.
     */
    @Mapping(source = "pid", target = "identityId")
    @Mapping(target = "identityStatus", ignore = true)
    DriverIdentityResponseDTO toIdentityDTO(DriverIdentity identity);

    /**
     * Maps {@link DriverLicense} entity to DTO.
     */
    @Mapping(target = "identityStatus", ignore = true)
    DriverLicenseResponseDTO toLicenseDTO(DriverLicense license);

    /**
     * Maps {@link DriverAdditionalIdentity} entity to DTO.
     */
    @Mapping(target = "identityStatus", ignore = true)
    DriverAdditionalIdentityResponseDTO toAdditionalIdentityDTO(DriverAdditionalIdentity additionalIdentity);

    // ----------------------------
    //  Post-Mapping Custom Logic
    // ----------------------------

    @AfterMapping
    default void setIdentityStatus(@MappingTarget DriverIdentityResponseDTO dto, DriverIdentity entity) {
        dto.setIdentityStatus(mapVerificationStatus(entity.getVerificationStatus(), entity.getExpiryDate()));
    }

    @AfterMapping
    default void setLicenseStatus(@MappingTarget DriverLicenseResponseDTO dto, DriverLicense entity) {
        dto.setIdentityStatus(mapVerificationStatus(entity.getVerificationStatus(), entity.getExpiryDate()));
    }

    @AfterMapping
    default void setAdditionalIdentityStatus(@MappingTarget DriverAdditionalIdentityResponseDTO dto,
                                             DriverAdditionalIdentity entity) {
        dto.setIdentityStatus(mapVerificationStatus(entity.getVerificationStatus(), entity.getExpiryDate()));
    }

    // ----------------------------
    //  Helper Method
    // ----------------------------

    default DocumentStatus mapVerificationStatus(VerificationStatus status, LocalDate expiryDate) {
        if (status == null) {
            return DocumentStatus.PENDING;
        }

        LocalDate today = LocalDate.now();
        int expiryLimitDays = AppConstants.EXPIRATION_DATE_LIMIT_DAYS;

        // Handle expiry-based status changes
        if (expiryDate != null) {
            if (expiryDate.isBefore(today)) {
                return DocumentStatus.EXPIRED;
            }
            if (!expiryDate.isAfter(today.plusDays(expiryLimitDays))) {
                // Expiry date within limit range
                return DocumentStatus.EXPIRED_SOON;
            }
        }

        // Map normal verification states
        return switch (status) {
            case NOT_VERIFIED -> DocumentStatus.NOT_VERIFIED;
            case PENDING -> DocumentStatus.PENDING;
            case VERIFIED -> DocumentStatus.VERIFIED;
            case REJECTED -> DocumentStatus.REJECTED;
            case EXPIRED -> DocumentStatus.EXPIRED;
        };
    }
}