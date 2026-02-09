package com.raissasc.weather_forecast_api.client.forecast;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Component
@FeignClient(
        name = "openMeteoClient",
        url = "${clients.open-meteo.base-url}"
)
public interface OpenMeteoFeignClient {
    @GetMapping("/v1/forecast")
    OpenMeteoResponse getForecast(
            @RequestParam("latitude") double latitude,
            @RequestParam("longitude") double longitude,
            @RequestParam("current_weather") boolean currentWeather,
            @RequestParam("daily") String daily,
            @RequestParam("timezone") String timezone,
            @RequestParam("forecast_days") int forecastDays
    );
}
