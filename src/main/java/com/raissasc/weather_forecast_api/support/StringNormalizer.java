package com.raissasc.weather_forecast_api.support;

import org.springframework.stereotype.Component;

@Component
public class StringNormalizer {

    private static final String DEFAULT_COUNTRY = "BR";

    public String normalizeCountry(String country) {
        if (country == null || country.isBlank()) return DEFAULT_COUNTRY;
        return country.trim().toUpperCase();
    }
}
