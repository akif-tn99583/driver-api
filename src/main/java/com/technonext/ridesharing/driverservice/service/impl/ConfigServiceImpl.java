package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.config.ConfigConstants;
import com.technonext.ridesharing.driverservice.config.ConfigLoader;
import com.technonext.ridesharing.driverservice.model.dto.internal.CountryConfigDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.CurrencyDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.LoginMethodDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.AppConfigResponse;
import com.technonext.ridesharing.driverservice.model.enums.DeviceType;
import com.technonext.ridesharing.driverservice.model.enums.LanguageCode;
import com.technonext.ridesharing.driverservice.model.enums.PrimaryLoginMethod;
import com.technonext.ridesharing.driverservice.service.ConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Log4j2
public class ConfigServiceImpl implements ConfigService {

    private final ConfigLoader configLoader;

    @Override
    public AppConfigResponse getAppConfig() {
        ConfigConstants config = configLoader.getConfig();

        log.debug("Loading application config version {}", config.getVersion());

        return AppConfigResponse.builder()
                .configVersion(config.getVersion())
                .userAppRedirectionUrl(null)
                .onboardingImagePath(config.getOnboardingImageUrl())
                .termsUrl(config.getTermsUrl())
                .privacyPolicyUrl(config.getPrivacyPolicyUrl())
                .supportedCountries(List.of(buildBangladeshConfig(config)))
                .build();
    }

    @Override
    public String getConfigVersion() {
        ConfigConstants config = configLoader.getConfig();

        log.debug("Loading config version {}", config.getVersion());
        return config.getVersion();
    }

    private CountryConfigDTO buildBangladeshConfig(ConfigConstants config) {
        return CountryConfigDTO.builder()
                .countryCode("BD")
                .dialingCode("+880")
                .countryName("Bangladesh")
                .flagUrl(getFlagUrl("BD", config))
                .supportedCurrencies(List.of(currency("BDT", "Bangladeshi Taka", "৳")))
                .supportedLoginMethods(List.of(
                        loginMethod(DeviceType.ANDROID, PrimaryLoginMethod.MOBILE, PrimaryLoginMethod.GOOGLE, PrimaryLoginMethod.FACEBOOK, PrimaryLoginMethod.APPLE, PrimaryLoginMethod.EMAIL),
                        loginMethod(DeviceType.iOS, PrimaryLoginMethod.MOBILE, PrimaryLoginMethod.GOOGLE, PrimaryLoginMethod.FACEBOOK, PrimaryLoginMethod.APPLE, PrimaryLoginMethod.EMAIL)
                ))
                .supportedLanguages(List.of(LanguageCode.en, LanguageCode.bn))
                .build();
    }

    private String getFlagUrl(String countryCode, ConfigConstants config) {
        return String.format(config.getFlagUrlTemplate(), countryCode);
    }

    private static CurrencyDTO currency(String code, String name, String symbol) {
        return CurrencyDTO.builder()
                .currencyCode(code)
                .currencyName(name)
                .currencySymbol(symbol)
                .build();
    }

    private static LoginMethodDTO loginMethod(DeviceType deviceType, PrimaryLoginMethod... methods) {
        return LoginMethodDTO.builder()
                .deviceType(deviceType)
                .supportedMethods(List.of(methods))
                .build();
    }
}

