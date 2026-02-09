package com.raissasc.weather_forecast_api.repository;


import com.raissasc.weather_forecast_api.config.CacheConfig;
import com.raissasc.weather_forecast_api.model.CachedWeather;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Repository;

@Repository
public class WeatherCacheRepository {

    private final Cache cache;

    public WeatherCacheRepository(CacheManager cacheManager) {
        this.cache = cacheManager.getCache(CacheConfig.WEATHER_BY_ZIP_CACHE);
        if (this.cache == null) throw new IllegalStateException("Cache not configured");
    }

    public CachedWeather get(String key) {
        return cache.get(key, CachedWeather.class);
    }

    public void put(String key, CachedWeather value) {
        cache.put(key, value);
    }
}