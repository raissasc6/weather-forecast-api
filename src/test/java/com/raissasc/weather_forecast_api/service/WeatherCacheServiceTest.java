package com.raissasc.weather_forecast_api.service;

import com.raissasc.weather_forecast_api.model.CachedWeather;
import com.raissasc.weather_forecast_api.model.WeatherResponse;
import com.raissasc.weather_forecast_api.repository.WeatherCacheRepository;
import com.raissasc.weather_forecast_api.service.cache.WeatherCacheService;
import com.raissasc.weather_forecast_api.helper.TestHelper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;

class WeatherCacheServiceTest {

    private WeatherCacheRepository repository = mock(WeatherCacheRepository.class);

    private WeatherCacheService service = new WeatherCacheService(repository);

    @Test
    void shouldReturnCachedDataWhenExist() {
        WeatherResponse cacheResponse = TestHelper.mockWeatherResponse(true, Instant.parse("2026-02-06T12:00:00Z"));


        Instant cachedAt = Instant.parse("2026-02-06T12:00:00Z");
        when(repository.get("BR:15000-000")).thenReturn(new CachedWeather(cacheResponse, cachedAt));

        Supplier<WeatherResponse> supplier = mock(Supplier.class);

        WeatherResponse result = service.getOrCompute("BR:15000-000", supplier);

        assertThat(result.fromCache()).isTrue();
        assertThat(result.cachedAt()).isEqualTo(cachedAt);
        verify(supplier, never()).get();
        verify(repository, never()).put(anyString(), any());
    }

    @Test
    void shouldCallSupplierWhenNoCache() {
        when(repository.get("BR:15000-000")).thenReturn(null);

        WeatherResponse weatherResponse = TestHelper.mockWeatherResponse(false, null);

        Supplier<WeatherResponse> supplier = () -> weatherResponse;

        WeatherResponse result = service.getOrCompute("BR:15000-000", supplier);

        assertThat(result.fromCache()).isFalse();
        assertThat(result.cachedAt()).isNotNull();

        ArgumentCaptor<CachedWeather> captor = ArgumentCaptor.forClass(CachedWeather.class);
        verify(repository).put(eq("BR:15000-000"), captor.capture());
        assertThat(captor.getValue().data()).isSameAs(weatherResponse);
    }
}
