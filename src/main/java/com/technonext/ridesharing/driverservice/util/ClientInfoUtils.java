package com.technonext.ridesharing.driverservice.util;

import com.technonext.ridesharing.driverservice.model.dto.internal.ClientInfo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

public class ClientInfoUtils {

    private ClientInfoUtils() {
        // Utility class
    }

    public static ClientInfo getClientInfo() {
        HttpServletRequest request = getCurrentRequest();
        if (request == null) {
            return new ClientInfo(null, null);
        }

        // Get IP address
        String ipAddress = Optional.ofNullable((String) request.getAttribute("clientIp"))
                .filter(ip -> !ip.isBlank())
                .orElse(Optional.ofNullable(request.getRemoteAddr())
                        .filter(ip -> !ip.isBlank())
                        .orElse(null));

        // Get User-Agent
        String userAgent = Optional.ofNullable((String) request.getAttribute("userAgent"))
                .filter(ua -> !ua.isBlank())
                .orElse(Optional.ofNullable(request.getHeader("User-Agent"))
                        .filter(ua -> !ua.isBlank())
                        .orElse(null));

        return new ClientInfo(ipAddress, userAgent);
    }

    private static HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes == null) return null;

        return attributes.getRequest();
    }
}
