package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.constant.statusdictionary.AddressStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.AddressException;
import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.model.dto.internal.AddressDTO;
import com.technonext.ridesharing.driverservice.model.dto.request.CreateAddressRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.AddressResponseDTO;
import com.technonext.ridesharing.driverservice.model.entity.Address;
import com.technonext.ridesharing.driverservice.model.entity.AddressType;
import com.technonext.ridesharing.driverservice.model.mapper.AddressMapper;
import com.technonext.ridesharing.driverservice.repository.AddressRepository;
import com.technonext.ridesharing.driverservice.repository.AddressTypeRepository;
import com.technonext.ridesharing.driverservice.security.util.SecurityUtils;
import com.technonext.ridesharing.driverservice.service.AddressService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.technonext.ridesharing.driverservice.util.LocationUtil.normalize;

@Service
@RequiredArgsConstructor
@Transactional
public class AddressServiceImpl implements AddressService {

    public static final String ADDRESS_TYPE_SAVED = "SAVED";

    private final AddressRepository addressRepository;
    private final AddressTypeRepository addressTypeRepository;
    private final AddressMapper addressMapper;
    private final SecurityUtils securityUtils;

    @Override
    public AddressDTO saveAddress(CreateAddressRequest request) throws AddressException, DriverException {
        String driverId = securityUtils.getCurrentDriverId();

        // Step 1: Validate Address Type
        AddressType addressType = addressTypeRepository.findByName(request.getAddressType())
                .orElseThrow(() -> new AddressException(
                        AddressStatusDictionary.ADDRESS_TYPE_NOT_FOUND.getMessage(),
                        AddressStatusDictionary.ADDRESS_TYPE_NOT_FOUND.getStatusCode()
                ));

        //Step 2: Handle address type restrictions
        validateAddressLimitations(driverId, addressType, request);

        if (addressRepository.existsByDriverIdAndLatAndLng(driverId, normalize(request.getLat()), normalize(request.getLng()))) {
            throw new AddressException(
                    AddressStatusDictionary.ADDRESS_ALREADY_EXISTS.getMessage(),
                    AddressStatusDictionary.ADDRESS_ALREADY_EXISTS.getStatusCode()
            );
        }

        // Step 4: Map DTO to Entity and save
        Address address = addressMapper.toEntity(request, driverId, addressType);
        Address savedAddress = addressRepository.save(address);

        // Step 5: Return DTO
        return addressMapper.toAddressDTO(savedAddress);
    }

    @Override
    public AddressDTO updateAddress(Long addressId, CreateAddressRequest request) throws AddressException, DriverException {
        String driverId = securityUtils.getCurrentDriverId();

        Address existing = addressRepository.findById(addressId)
                .filter(a -> a.getDriverId().equals(driverId) && a.isActive())
                .orElseThrow(() -> new AddressException(
                        AddressStatusDictionary.ADDRESS_NOT_FOUND.getMessage(),
                        AddressStatusDictionary.ADDRESS_NOT_FOUND.getStatusCode()
                ));

        AddressType addressType = addressTypeRepository.findByName(request.getAddressType())
                .orElseThrow(() -> new AddressException(
                        AddressStatusDictionary.ADDRESS_TYPE_NOT_FOUND.getMessage(),
                        AddressStatusDictionary.ADDRESS_TYPE_NOT_FOUND.getStatusCode()
                ));

        // Handle display name validation
        if (addressType.equals(ADDRESS_TYPE_SAVED) && (Objects.isNull(request.getDisplayName()) || request.getDisplayName().isBlank())) {
            throw new AddressException(
                    AddressStatusDictionary.DISPLAY_NAME_REQUIRED.getMessage(),
                    AddressStatusDictionary.DISPLAY_NAME_REQUIRED.getStatusCode()
            );
        }

        existing.setAddressType(addressType);

        // Map remaining fields using MapStruct
        addressMapper.updateAddressFromDTO(request, existing);

        Address saved = addressRepository.save(existing);
        return addressMapper.toAddressDTO(saved);
    }


    @Override
    public List<AddressResponseDTO> getUserAddressesByAddressTypes(List<String> addressTypes)
            throws AddressException, DriverException {

        String driverId = securityUtils.getCurrentDriverId();

        try {
            // Validate address types exist in the system if provided
            if (!CollectionUtils.isEmpty(addressTypes)) {
                List<AddressType> validTypes = addressTypeRepository.findAllByNameIn(addressTypes);
                List<String> validTypeNames = validTypes.stream()
                        .map(AddressType::getName)
                        .toList();

                List<String> invalidTypes = addressTypes.stream()
                        .filter(type -> !validTypeNames.contains(type))
                        .toList();

                if (!invalidTypes.isEmpty()) {
                    throw new AddressException(
                            AddressStatusDictionary.ADDRESS_TYPE_NOT_FOUND.getMessage() + "provided",
                            AddressStatusDictionary.ADDRESS_TYPE_NOT_FOUND.getStatusCode()
                    );
                }
            }

            // Fetch addresses using QueryDSL
            List<Address> addresses = addressRepository.findAddressesByUserIdAndAddressTypes(driverId, addressTypes);

            // Group addresses by type and convert to DTOs
            Map<String, List<AddressDTO>> groupedByType = addresses.stream()
                    .collect(Collectors.groupingBy(
                            address -> address.getAddressType().getName(),
                            Collectors.mapping(addressMapper::toAddressDTO, Collectors.toList())
                    ));

            return groupedByType.entrySet().stream()
                    .map(entry -> AddressResponseDTO.builder()
                            .addressType(entry.getKey())
                            .addresses(entry.getValue())
                            .build())
                    .toList();

        } catch (Exception e) {
            throw new AddressException(
                    AddressStatusDictionary.ADDRESS_FETCH_FAILED.getMessage(),
                    AddressStatusDictionary.ADDRESS_FETCH_FAILED.getStatusCode());
        }
    }


    public void deleteAddress(Long addressId) throws AddressException {
        String driverId = securityUtils.getCurrentDriverId();

        Address existing = addressRepository.findById(addressId)
                .filter(a -> a.getDriverId().equals(driverId))
                .orElseThrow(() -> new AddressException(
                        AddressStatusDictionary.ADDRESS_NOT_FOUND.getMessage(),
                        AddressStatusDictionary.ADDRESS_NOT_FOUND.getStatusCode()));

        addressRepository.delete(existing);// Hard delete
    }

    private void validateAddressLimitations(String driverId, AddressType addressType, CreateAddressRequest request) throws AddressException {

        Integer maxLimit = addressType.getMaxLimit();

        // Fetch count once
        Integer count = addressRepository.countByDriverIdAndAddressType(driverId, addressType);

        if (count >= maxLimit) {
            throw new AddressException(
                    AddressStatusDictionary.EXCEEDS_MAX_SAVED_ADDRESS_LIMIT.getMessage(),
                    AddressStatusDictionary.EXCEEDS_MAX_SAVED_ADDRESS_LIMIT.getStatusCode());
        }

        // If address type is "SAVED", validate display name

        if (ADDRESS_TYPE_SAVED.equals(addressType.getName())) {
            if (request.getDisplayName() == null || request.getDisplayName().isBlank()) {
                throw new AddressException(
                        AddressStatusDictionary.DISPLAY_NAME_REQUIRED.getMessage(),
                        AddressStatusDictionary.DISPLAY_NAME_REQUIRED.getStatusCode()
                );
            }
        }
    }
}

