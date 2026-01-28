package com.technonext.ridesharing.driverservice.model.dto.internal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CurrencyDTO {
    private String currencyCode;
    private String currencyName;
    private String currencySymbol;
}