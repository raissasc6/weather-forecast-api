package com.raissasc.weather_forecast_api.model;

import java.time.Instant;

public record CachedWeather(
        WeatherResponse data,
        Instant cachedAt
) {}