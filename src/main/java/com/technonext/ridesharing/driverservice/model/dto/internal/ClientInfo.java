package com.technonext.ridesharing.driverservice.model.dto.internal;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ClientInfo {
    private final String ipAddress;
    private final String userAgent;
}
