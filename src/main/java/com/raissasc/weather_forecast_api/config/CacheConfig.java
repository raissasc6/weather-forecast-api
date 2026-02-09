package com.raissasc.weather_forecast_api.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@EnableCaching
public class CacheConfig {

    public static final String WEATHER_BY_ZIP_CACHE = "weatherByZipCode";
    private static final Duration TTL = Duration.ofMinutes(15);
    private static final int MAX_CACHE_ENTRIES = 5_000;
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager(WEATHER_BY_ZIP_CACHE);
        manager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(TTL)
                .maximumSize(MAX_CACHE_ENTRIES));
        return manager;
    }
}