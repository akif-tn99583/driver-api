package com.technonext.ridesharing.driverservice.model.dto.internal;

import com.technonext.ridesharing.driverservice.model.enums.LanguageCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CountryConfigDTO {
    private String countryCode;
    private String dialingCode;
    private String countryName;
    private String flagUrl;
    private List<CurrencyDTO> supportedCurrencies;
    private List<LoginMethodDTO> supportedLoginMethods;
    private List<LanguageCode> supportedLanguages;
}