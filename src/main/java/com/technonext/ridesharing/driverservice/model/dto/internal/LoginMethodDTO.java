package com.technonext.ridesharing.driverservice.model.dto.internal;

import com.technonext.ridesharing.driverservice.model.enums.DeviceType;
import com.technonext.ridesharing.driverservice.model.enums.PrimaryLoginMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginMethodDTO {
    private DeviceType deviceType;
    private List<PrimaryLoginMethod> supportedMethods;
}
