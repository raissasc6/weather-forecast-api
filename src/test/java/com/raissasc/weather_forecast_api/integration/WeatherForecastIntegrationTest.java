package com.raissasc.weather_forecast_api.integration;

import com.raissasc.weather_forecast_api.client.forecast.OpenMeteoFeignClient;
import com.raissasc.weather_forecast_api.client.forecast.OpenMeteoResponse;
import com.raissasc.weather_forecast_api.client.geocoding.ZippopotamFeignClient;
import com.raissasc.weather_forecast_api.client.geocoding.ZippopotamResponse;
import com.raissasc.weather_forecast_api.model.CachedWeather;
import com.raissasc.weather_forecast_api.repository.WeatherCacheRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class WeatherForecastIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ZippopotamFeignClient zippopotamFeignClient;

    @MockitoBean
    private OpenMeteoFeignClient openMeteoFeignClient;

    @MockitoBean
    private WeatherCacheRepository cacheRepository;

    private final Map<String, CachedWeather> cacheStore = new ConcurrentHashMap<>();

    @BeforeEach
    void setupCacheMock() {
        cacheStore.clear();

        when(cacheRepository.get(anyString()))
                .thenAnswer(inv -> cacheStore.get(inv.getArgument(0)));

        doAnswer(inv -> {
            String key = inv.getArgument(0);
            CachedWeather value = inv.getArgument(1);
            cacheStore.put(key, value);
            return null;
        }).when(cacheRepository).put(anyString(), any(CachedWeather.class));
    }

    @Test
    void shouldReturnFromCacheOnSecondCall() throws Exception {
        when(zippopotamFeignClient.getByZip("BR", "15000-000"))
                .thenReturn(new ZippopotamResponse(
                        "BR",
                        List.of(new ZippopotamResponse.Place("15000-000", "-20.4801", "-50.0127"))
                ));

        when(openMeteoFeignClient.getForecast(
                eq(-20.4801), eq(-50.0127),
                eq(true),
                eq("temperature_2m_max,temperature_2m_min"),
                eq("auto"),
                eq(7)
        )).thenReturn(new OpenMeteoResponse(
                new OpenMeteoResponse.CurrentWeather(25.0),
                new OpenMeteoResponse.Daily(
                        List.of("2026-02-06", "2026-02-07"),
                        List.of(30.0, 35.0),
                        List.of(20.0, 25.0)
                )
        ));

        mvc.perform(get("/weather-forecast").param("zipcode", "15000-000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fromCache").value(false))
                .andExpect(jsonPath("$.currentTemperature.celsius").value(25.0))
                .andExpect(jsonPath("$.location.country").value("BR"))
                .andExpect(jsonPath("$.location.zipCode").value("15000-000"));

        // second call
        mvc.perform(get("/weather-forecast").param("zipcode", "15000-000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fromCache").value(true))
                .andExpect(jsonPath("$.currentTemperature.celsius").value(25.0));

        verify(zippopotamFeignClient, times(1)).getByZip("BR", "15000-000");
        verify(openMeteoFeignClient, times(1)).getForecast(
                eq(-20.4801), eq(-50.0127),
                eq(true),
                eq("temperature_2m_max,temperature_2m_min"),
                eq("auto"),
                eq(7)
        );
    }
}
