package com.raissasc.weather_forecast_api.helper;

import com.raissasc.weather_forecast_api.model.DailyForecast;
import com.raissasc.weather_forecast_api.model.Location;
import com.raissasc.weather_forecast_api.model.Temperature;
import com.raissasc.weather_forecast_api.model.WeatherResponse;

import java.time.Instant;
import java.util.List;

public final class TestHelper {

    private TestHelper() {}

    public static WeatherResponse mockWeatherResponse(Boolean isCached, Instant instant) {
        return new WeatherResponse(
                new Temperature(30, 86),
                new DailyForecast("2026-02-06", new Temperature(30, 86), new Temperature(25, 77)),
                List.of(
                        new DailyForecast("2026-02-06", new Temperature(30, 86), new Temperature(25, 77)),
                        new DailyForecast("2026-02-07", new Temperature(30, 86), new Temperature(25, 77))),
                new Location("BR", "15000000", -20.0, -50.0),
                isCached, instant
        );
    }
}
