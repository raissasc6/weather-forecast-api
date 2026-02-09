package com.raissasc.weather_forecast_api.service;

import com.raissasc.weather_forecast_api.model.Location;
import com.raissasc.weather_forecast_api.model.WeatherResponse;
import com.raissasc.weather_forecast_api.service.cache.WeatherCacheService;
import com.raissasc.weather_forecast_api.service.mapper.WeatherResponseMapper;
import com.raissasc.weather_forecast_api.service.port.ForecastPort;
import com.raissasc.weather_forecast_api.service.port.GeocodingPort;
import com.raissasc.weather_forecast_api.support.StringNormalizer;
import org.springframework.stereotype.Service;

@Service
public class WeatherForecastService {

    private final StringNormalizer stringNormalizer;
    private final WeatherCacheService cacheService;
    private final GeocodingPort geocoding;
    private final ForecastPort forecast;
    private final WeatherResponseMapper mapper;

    public WeatherForecastService(
            StringNormalizer stringNormalizer,
            WeatherCacheService cacheService,
            GeocodingPort geocoding,
            ForecastPort forecast,
            WeatherResponseMapper mapper
    ) {
        this.stringNormalizer = stringNormalizer;
        this.cacheService = cacheService;
        this.geocoding = geocoding;
        this.forecast = forecast;
        this.mapper = mapper;
    }

    public WeatherResponse getWeatherForecast(String zipcode, String country) {
        String normalizedCountry = stringNormalizer.normalizeCountry(country);
        String cacheKey = normalizedCountry + ":" + zipcode;

        return cacheService.getOrCompute(cacheKey, () -> {
            Location location = geocoding.getLocation(normalizedCountry, zipcode);
            var forecastResponse = forecast.getForecast(location.latitude(), location.longitude());
            return mapper.toResponse(location, forecastResponse);
        });
    }
}
