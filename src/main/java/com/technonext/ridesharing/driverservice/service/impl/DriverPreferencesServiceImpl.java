package com.technonext.ridesharing.driverservice.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.ridesharing.driverservice.exception.BadRequestAlertException;
import com.technonext.ridesharing.driverservice.model.dto.request.DriverPreferencesUpdateRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverPreferencesResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.PaginatedResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.Pagination;
import com.technonext.ridesharing.driverservice.model.entity.Driver;
import com.technonext.ridesharing.driverservice.model.entity.CategoryPreferenceRule;
import com.technonext.ridesharing.driverservice.model.entity.ServiceCategoryRule;
import com.technonext.ridesharing.driverservice.repository.DriverRepository;
import com.technonext.ridesharing.driverservice.repository.preferences.CategoryPreferenceRuleRepository;
import com.technonext.ridesharing.driverservice.repository.preferences.ServiceCategoryRuleRepository;
import com.technonext.ridesharing.driverservice.security.util.SecurityUtils;
import com.technonext.ridesharing.driverservice.service.DriverPreferencesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

import static com.technonext.ridesharing.driverservice.service.impl.DriverPreferencesServiceImpl.RedisKeys.driverPrefsKey;

@Service
@RequiredArgsConstructor
@Slf4j
public class DriverPreferencesServiceImpl implements DriverPreferencesService {

    private final DriverRepository driverRepository;
    private final ServiceCategoryRuleRepository serviceCategoryRuleRepository;
    private final CategoryPreferenceRuleRepository categoryPreferenceRuleRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final SecurityUtils securityUtils;

    @Value("${spring.timezone:Asia/Dhaka}")
    private String timezone;

    /**
     * Calculates the duration until the next midnight (12:00 AM).
     * This ensures all cached preferences expire at midnight every night.
     *
     * @return Duration until next midnight
     */
    private Duration calculateTimeUntilMidnight() {
        ZoneId zoneId = ZoneId.of(timezone);
        LocalDateTime now = LocalDateTime.now(zoneId);
        LocalDateTime nextMidnight = LocalDate.now(zoneId).plusDays(1).atStartOfDay();
        
        long secondsUntilMidnight = ChronoUnit.SECONDS.between(now, nextMidnight);
        
        // If somehow we're exactly at midnight or calculation gives 0, set it to 24 hours
        if (secondsUntilMidnight <= 0) {
            secondsUntilMidnight = 24L * 60 * 60;
        }
        
        log.debug("Time until next midnight: {} seconds ({} hours)", 
                secondsUntilMidnight, secondsUntilMidnight / 3600.0);
        
        return Duration.ofSeconds(secondsUntilMidnight);
    }

    @Override
    public DriverPreferencesResponse getPreferencesByServiceType(String requestedServiceType) {
        String principal = securityUtils.getCurrentDriverId();
        
        // Validate driver exists
        driverRepository.findByPid(principal)
                .orElseThrow(() -> new NoSuchElementException("Driver not found for ID: " + principal));

        String serviceType = requestedServiceType.toUpperCase(); // Normalize to uppercase

        String cacheKey = driverPrefsKey(principal, serviceType);
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            try {
                return objectMapper.readValue(cached, DriverPreferencesResponse.class);
            } catch (Exception e) {
                log.warn("Failed to parse cached driver preferences for key {}", cacheKey, e);
            }
        }

        List<ServiceCategoryRule> categoryRules = serviceCategoryRuleRepository.findByServiceTypeWithCategory(serviceType);
        List<Long> scrIds = categoryRules.stream().map(ServiceCategoryRule::getId).toList();

        Map<Long, List<CategoryPreferenceRule>> preferencesByCategoryRuleId = categoryPreferenceRuleRepository
                .findByServiceCategoryRuleIdsWithPreference(scrIds)
                .stream()
                .collect(Collectors.groupingBy(cpr -> cpr.getServiceCategoryRule().getId()));

        DriverPreferencesResponse response = buildDriverPreferencesResponse(categoryRules, preferencesByCategoryRuleId);

        try {
            Duration ttl = calculateTimeUntilMidnight();
            redisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(response), ttl);
            log.info("Cached driver preferences for key {} with TTL until midnight: {} seconds", 
                    cacheKey, ttl.getSeconds());
        } catch (Exception e) {
            log.warn("Failed to cache driver preferences for key {}", cacheKey, e);
        }

        return response;
    }

    @Override
    public void updateCurrentDriverPreferencesPartial(String serviceType, DriverPreferencesUpdateRequest request) {
        String principal = securityUtils.getCurrentDriverId();
        String normalizedServiceType = serviceType.toUpperCase();

        // Get existing preferences
        DriverPreferencesResponse existing = getPreferencesByServiceType(normalizedServiceType);

        // Apply partial updates
        request.getServices().forEach(serviceUpdate -> updateServicePreferences(existing, serviceUpdate));

        // Validate: ensure at least one preference is selected for requested, selected categories
        validateRequestedCategories(existing, request);

        // Save updated preferences to Redis
        savePreferencesToCache(principal, normalizedServiceType, existing);
    }

    private void updateServicePreferences(DriverPreferencesResponse existing, 
                                         DriverPreferencesUpdateRequest.ServiceUpdateRequest serviceUpdate) {
        findServiceByCategory(existing, serviceUpdate.getCategory())
                .ifPresent(existingService -> {
                    updateServiceSelectedStatus(existingService, serviceUpdate);
                    updatePreferencesForService(existingService, serviceUpdate);
                });
    }

    private Optional<DriverPreferencesResponse.ServiceCategoryDto> findServiceByCategory(
            DriverPreferencesResponse existing, String category) {
        return existing.getServices().stream()
                .filter(service -> service.getCategory().equalsIgnoreCase(category))
                .findFirst();
    }

    private void updateServiceSelectedStatus(DriverPreferencesResponse.ServiceCategoryDto existingService,
                                            DriverPreferencesUpdateRequest.ServiceUpdateRequest serviceUpdate) {
        if (serviceUpdate.getSelected() != null) {
            existingService.setSelected(serviceUpdate.getSelected());
        }
    }

    private void updatePreferencesForService(DriverPreferencesResponse.ServiceCategoryDto existingService,
                                            DriverPreferencesUpdateRequest.ServiceUpdateRequest serviceUpdate) {
        if (serviceUpdate.getPreferences() == null) {
            return;
        }

        serviceUpdate.getPreferences().forEach(prefUpdate -> 
            findPreferenceByName(existingService, prefUpdate.getName())
                .ifPresent(existingPref -> updatePreferenceSelectedStatus(existingPref, prefUpdate))
        );
    }

    private Optional<DriverPreferencesResponse.PreferenceDto> findPreferenceByName(
            DriverPreferencesResponse.ServiceCategoryDto service, String name) {
        return service.getPreferences().stream()
                .filter(pref -> pref.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    private void updatePreferenceSelectedStatus(DriverPreferencesResponse.PreferenceDto existingPref,
                                               DriverPreferencesUpdateRequest.PreferenceUpdateRequest prefUpdate) {
        if (prefUpdate.getSelected() != null) {
            existingPref.setSelected(prefUpdate.getSelected());
        }
    }

    private void savePreferencesToCache(String principal, String serviceType, DriverPreferencesResponse preferences) {
        String cacheKey = driverPrefsKey(principal, serviceType);
        try {
            Duration ttl = calculateTimeUntilMidnight();
            redisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(preferences), ttl);
            log.info("Updated cached driver preferences for key {} with TTL until midnight: {} seconds", 
                    cacheKey, ttl.getSeconds());
        } catch (Exception e) {
            log.warn("Failed to write updated driver preferences to cache for key {}", cacheKey, e);
        }
    }

    private void validateRequestedCategories(DriverPreferencesResponse updated, DriverPreferencesUpdateRequest request) {
        if (request == null || request.getServices() == null) {
            return;
        }

        request.getServices().stream()
                .filter(this::isValidServiceRequest)
                .forEach(requestedService -> validateCategoryHasSelectedPreference(updated, requestedService));
    }

    private boolean isValidServiceRequest(DriverPreferencesUpdateRequest.ServiceUpdateRequest service) {
        return service != null && service.getCategory() != null;
    }

    private void validateCategoryHasSelectedPreference(DriverPreferencesResponse updated, 
                                                      DriverPreferencesUpdateRequest.ServiceUpdateRequest requestedService) {
        updated.getServices().stream()
                .filter(s -> s.getCategory().equalsIgnoreCase(requestedService.getCategory()))
                .filter(DriverPreferencesResponse.ServiceCategoryDto::isSelected)
                .forEach(this::ensureAtLeastOnePreferenceSelected);
    }

    private void ensureAtLeastOnePreferenceSelected(DriverPreferencesResponse.ServiceCategoryDto category) {
        boolean anySelected = category.getPreferences() != null 
                && category.getPreferences().stream()
                        .anyMatch(DriverPreferencesResponse.PreferenceDto::isSelected);
        
        if (!anySelected) {
            throw new BadRequestAlertException(
                    String.format("At least one preference must be selected for category '%s'", category.getCategory()),
                    "DRIVER_PREFERENCES",
                    "VALIDATION_ERROR");
        }
    }

    @Override
    public PaginatedResponse<DriverPreferencesResponse> getDriversPreferencesByIds(List<String> driverIds, String serviceType, int page, int size) {
        // Validate and limit page size to max 100
        int validatedSize = Math.min(size, 100);
        
        String normalizedServiceType = serviceType.toUpperCase();
        
        // Create pageable with sorting by driver id descending
        Pageable pageable = PageRequest.of(page, validatedSize, Sort.by("id").descending());
        
        // Fetch only the required page from database
        Page<Driver> driversPage = driverRepository.findByPidIn(driverIds, pageable);
        
        // Pre-fetch category rules and preferences for the service type
        List<ServiceCategoryRule> categoryRules = serviceCategoryRuleRepository.findByServiceTypeWithCategory(normalizedServiceType);
        List<Long> scrIds = categoryRules.stream().map(ServiceCategoryRule::getId).toList();
        
        Map<Long, List<CategoryPreferenceRule>> preferencesByCategoryRuleId = categoryPreferenceRuleRepository
                .findByServiceCategoryRuleIdsWithPreference(scrIds)
                .stream()
                .collect(Collectors.groupingBy(cpr -> cpr.getServiceCategoryRule().getId()));
        
        // Build preferences for each driver
        List<DriverPreferencesResponse> driverPreferencesList = driversPage.getContent().stream()
                .map(driver -> buildDriverPreferencesResponse(categoryRules, preferencesByCategoryRuleId))
                .toList();
        
        // Build pagination metadata
        Pagination pagination = Pagination.builder()
                .pageNumber(driversPage.getNumber())
                .pageSize(driversPage.getSize())
                .totalElements(driversPage.getTotalElements())
                .totalPages(driversPage.getTotalPages())
                .first(driversPage.isFirst())
                .last(driversPage.isLast())
                .build();
        
        return PaginatedResponse.<DriverPreferencesResponse>builder()
                .content(driverPreferencesList)
                .pagination(pagination)
                .build();
    }

    private DriverPreferencesResponse buildDriverPreferencesResponse(
            List<ServiceCategoryRule> categoryRules,
            Map<Long, List<CategoryPreferenceRule>> preferencesByCategoryRuleId) {
        
        List<DriverPreferencesResponse.ServiceCategoryDto> services = categoryRules.stream()
                .map(scr -> {
                    List<CategoryPreferenceRule> prefs = preferencesByCategoryRuleId.getOrDefault(scr.getId(),
                            Collections.emptyList());
                    return DriverPreferencesResponse.ServiceCategoryDto.builder()
                            .category(scr.getCategory().getName())
                            .iconUrl(scr.getCategory().getIconUrl())
                            .isDisabled(Boolean.FALSE.equals(scr.getIsEnabled()))
                            .isSelected(Boolean.TRUE.equals(scr.getIsSelected()))
                            .preferences(prefs.stream().map(pr -> DriverPreferencesResponse.PreferenceDto.builder()
                                    .name(pr.getPreference().getName())
                                    .iconUrl(pr.getPreference().getIconUrl())
                                    .isDisabled(Boolean.FALSE.equals(pr.getIsEnabled()))
                                    .isSelected(Boolean.TRUE.equals(pr.getIsSelected()))
                                    .build()).toList())
                            .build();
                })
                .toList();

        return DriverPreferencesResponse.builder()
                .services(services)
                .build();
    }

    public static final class RedisKeys {
        private static final String DRIVER_PREFS_PREFIX = "driver:prefs:";

        private RedisKeys() {
            // Private constructor to hide the implicit public one
        }

        public static String driverPrefsKey(String driverIdentifier, String serviceType) {
            return DRIVER_PREFS_PREFIX + driverIdentifier + ":" + serviceType;
        }
    }
}
