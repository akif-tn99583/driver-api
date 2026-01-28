package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.exception.AddressException;
import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.model.dto.request.CreateAddressRequest;
import com.technonext.ridesharing.driverservice.model.dto.internal.AddressDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.AddressResponseDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface AddressService {
    AddressDTO saveAddress(CreateAddressRequest request) throws AddressException, DriverException;
    AddressDTO updateAddress(@NotNull Long addressId, @Valid CreateAddressRequest request) throws AddressException, DriverException;
    List<AddressResponseDTO> getUserAddressesByAddressTypes(List<String> addressTypes) throws AddressException, DriverException;
    void deleteAddress(Long addressId) throws AddressException;
}
