package com.technonext.ridesharing.driverservice.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class LocationUtil {

    private static final int COORD_SCALE = 7;

    public static BigDecimal normalize(BigDecimal value) {
        return value.setScale(COORD_SCALE, RoundingMode.HALF_UP);
    }
}