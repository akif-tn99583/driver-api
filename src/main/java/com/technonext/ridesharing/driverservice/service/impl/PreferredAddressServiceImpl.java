package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.constant.statusdictionary.DriverStatusDictionary;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.PreferredAddressStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.model.dto.request.SetDriverPreferredAddressRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.PreferredAddressResponse;
import com.technonext.ridesharing.driverservice.model.entity.Driver;
import com.technonext.ridesharing.driverservice.model.entity.scylla.DriverPreferredAddressScylla;
import com.technonext.ridesharing.driverservice.model.entity.DriverPreferredAddress;
import com.technonext.ridesharing.driverservice.model.mapper.DriverPreferredAddressScyllaMapper;
import com.technonext.ridesharing.driverservice.repository.DriverPreferredAddressRepository;
import com.technonext.ridesharing.driverservice.repository.DriverRepository;
import com.technonext.ridesharing.driverservice.repository.scylla.DriverPreferredAddressScyllaRepository;
import com.technonext.ridesharing.driverservice.service.PreferredAddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Log4j2
public class PreferredAddressServiceImpl implements PreferredAddressService {

    private final DriverPreferredAddressScyllaRepository driverPreferredAddressScyllaRepository;
    private final DriverPreferredAddressRepository driverPreferredAddressRepository;
    private final DriverRepository driverRepository;
    private final DriverPreferredAddressScyllaMapper driverPreferredAddressScyllaMapper;

    @Override
    @Transactional
    public PreferredAddressResponse setDriverPreferredAddress(String driverId, SetDriverPreferredAddressRequest request) throws DriverException {
        // Check if driver exists
        driverRepository.findByPid(driverId)
                .orElseThrow(() -> new DriverException(
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                        DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
                ));

        // Reset all existing preferred addresses for this driver
        resetDriverPreferredAddress(driverId);

        // Create new address in ScyllaDB
        DriverPreferredAddressScylla addressDetails = driverPreferredAddressScyllaMapper.toEntity(request, driverId);
        DriverPreferredAddressScylla savedAddressDetails = driverPreferredAddressScyllaRepository.save(addressDetails);

        // Create mapping in PostgreSQL
        DriverPreferredAddress driverPreferredAddress = DriverPreferredAddress.builder()
                .driverId(driverId)
                .addressId(savedAddressDetails.getId())
                .reset(false)
                .build();
        driverPreferredAddressRepository.save(driverPreferredAddress);

        log.info("Set preferred address for driver {} with address id {}", driverId, savedAddressDetails.getId());

        return driverPreferredAddressScyllaMapper.toResponse(savedAddressDetails);
    }

    @Override
    @Transactional
    public void resetDriverPreferredAddress(String driverId) throws DriverException {
        // Check if driver exists
        if (!driverRepository.existsByPid(driverId)) {
            throw new DriverException(
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
            );
        }

        // Reset all active preferred addresses in PostgreSQL
        LocalDateTime resetAt = LocalDateTime.now();
        driverPreferredAddressRepository.resetAllByDriverId(driverId, resetAt);

        log.info("Reset preferred addresses for driver {}", driverId);
    }

    @Override
    public PreferredAddressResponse getDriverPreferredAddress(String driverId) throws DriverException {
        // Check if driver exists
        if (!driverRepository.existsByPid(driverId)) {
            throw new DriverException(
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
            );
        }

        // Find the latest active address mapping in PostgreSQL
        List<DriverPreferredAddress> activeMappings = driverPreferredAddressRepository.findByDriverIdAndResetFalse(driverId);
        if (activeMappings.isEmpty()) {
            return null;
        }

        // Get the latest mapping (assuming they're ordered by creation time)
        DriverPreferredAddress latestMapping = activeMappings.stream()
                .max(java.util.Comparator.comparing(DriverPreferredAddress::getCreatedAt))
                .orElse(null);

        if (latestMapping == null) {
            return null;
        }

        // Get address details from ScyllaDB using the addressId
        List<DriverPreferredAddressScylla> addresses = driverPreferredAddressScyllaRepository.findByDriverId(driverId);
        return addresses.stream()
                .filter(address -> address.getId().equals(latestMapping.getAddressId()))
                .findFirst()
                .map(driverPreferredAddressScyllaMapper::toResponse)
                .orElse(null);
    }

}
