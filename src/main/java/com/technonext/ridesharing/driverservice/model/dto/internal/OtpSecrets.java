// ✅ OtpSecrets.java
package com.technonext.ridesharing.driverservice.model.dto.internal;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class OtpSecrets {
    String hashedIdentifierSecret;
    String hashedDeviceSecret;
    String identifier;
    String deviceId;
}