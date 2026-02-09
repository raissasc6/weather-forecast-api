package com.raissasc.weather_forecast_api.client.forecast;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record OpenMeteoResponse(
        @JsonProperty("current_weather") CurrentWeather currentWeather,
        @JsonProperty("daily") Daily daily
) {
    public record CurrentWeather(
            @JsonProperty("temperature") double temperature
    ) {}

    public record Daily(
            @JsonProperty("time") List<String> time,
            @JsonProperty("temperature_2m_max") List<Double> max,
            @JsonProperty("temperature_2m_min") List<Double> min
    ) {}
}
