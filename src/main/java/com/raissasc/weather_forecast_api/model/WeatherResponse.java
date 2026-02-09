package com.raissasc.weather_forecast_api.model;

import java.time.Instant;
import java.util.List;

public record WeatherResponse(
        Temperature currentTemperature,
        DailyForecast dailyForecast,
        List<DailyForecast> extendedForecast,
        Location location,
        boolean fromCache,
        Instant cachedAt
) {}