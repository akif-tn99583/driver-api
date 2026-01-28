package com.technonext.ridesharing.driverservice.model.dto.response;

import com.technonext.ridesharing.driverservice.model.dto.internal.AddressDTO;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class AddressResponseDTO {

    private String addressType;
    List<AddressDTO> addresses;
}
