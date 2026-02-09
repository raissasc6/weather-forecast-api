package com.raissasc.weather_forecast_api.service.cache;

import com.raissasc.weather_forecast_api.model.CachedWeather;
import com.raissasc.weather_forecast_api.model.WeatherResponse;
import com.raissasc.weather_forecast_api.repository.WeatherCacheRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.function.Supplier;

@Component
public class WeatherCacheService {

    private final WeatherCacheRepository repository;

    public WeatherCacheService(WeatherCacheRepository repository) {

        this.repository = repository;
    }

    public WeatherResponse getOrCompute(String cacheKey, Supplier<WeatherResponse> supplier) {
        CachedWeather cacheResult = repository.get(cacheKey);
        if (hasCachedResult(cacheResult)) {
            return enrichWithCacheData(cacheResult.data(), true, cacheResult.cachedAt());
        }

        WeatherResponse newResult = supplier.get();
        Instant now = Instant.now();

        repository.put(cacheKey, new CachedWeather(newResult, now));
        return enrichWithCacheData(newResult, false, now);
    }

    private boolean hasCachedResult(CachedWeather cached) {
        return cached != null && cached.data() != null;
    }

    private WeatherResponse enrichWithCacheData(WeatherResponse base, boolean fromCache, Instant cachedAt) {
        return new WeatherResponse(
                base.currentTemperature(),
                base.dailyForecast(),
                base.extendedForecast(),
                base.location(),
                fromCache,
                cachedAt
        );
    }
}
