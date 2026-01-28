package com.technonext.ridesharing.driverservice.client;

import com.technonext.ridesharing.driverservice.security.util.SecurityUtils;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

@Component
@Log4j2
@RequiredArgsConstructor
public class FeignInterceptor implements RequestInterceptor {

    private final SecurityUtils securityUtils;

    @Override
    public void apply(RequestTemplate template) {
        try {
            String token = securityUtils.getCurrentAccessToken(); // now returns String

            if (token != null && !token.isBlank()) {
                template.header("Authorization", "Bearer " + token);
                log.debug("JWT token added to Feign request → URL: {}", template.url());
            } else {
                log.debug("No JWT token found in SecurityContext for Feign request");
            }

        } catch (Exception e) {
            log.warn("Failed to attach JWT token to Feign request: {}", e.getMessage());
            // Optionally propagate
            // throw new RuntimeException("Unable to add JWT token to request", e);
        }
    }

}
