package com.raissasc.weather_forecast_api.model;

public record Location(
        String country,
        String zipCode,
        double latitude,
        double longitude
) {}