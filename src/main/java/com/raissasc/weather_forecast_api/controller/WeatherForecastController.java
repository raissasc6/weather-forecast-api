package com.raissasc.weather_forecast_api.controller;

import com.raissasc.weather_forecast_api.model.WeatherResponse;
import com.raissasc.weather_forecast_api.service.WeatherForecastService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "weather-forecast")
public class WeatherForecastController {

    private final WeatherForecastService weatherService;

    public WeatherForecastController(WeatherForecastService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping
    public WeatherResponse getWeather(
            @RequestParam String zipcode,
            @RequestParam(required = false, defaultValue = "BR") String country
    ) {
        return weatherService.getWeatherForecast(zipcode, country);
    }
}
