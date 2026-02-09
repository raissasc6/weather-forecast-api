package com.raissasc.weather_forecast_api.service;

import com.raissasc.weather_forecast_api.client.forecast.OpenMeteoResponse;
import com.raissasc.weather_forecast_api.model.Location;
import com.raissasc.weather_forecast_api.service.mapper.WeatherResponseMapper;
import com.raissasc.weather_forecast_api.support.TemperatureConverter;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WeatherResponseMapperTest {

    private final WeatherResponseMapper mapper =
            new WeatherResponseMapper(new TemperatureConverter());

    @Test
    void shouldMapDailyAndExtendedCForecast() {
        Location location = new Location("BR", "15000-000", -20.0, -50.0);

        OpenMeteoResponse meteo = new OpenMeteoResponse(
                new OpenMeteoResponse.CurrentWeather(25.0),
                new OpenMeteoResponse.Daily(
                        List.of("2026-02-06", "2026-02-07"),
                        List.of(30.0, 31.0),
                        List.of(20.0, 21.0)
                )
        );

        var resp = mapper.toResponse(location, meteo);

        assertThat(resp.location()).isEqualTo(location);

        assertThat(resp.currentTemperature().celsius()).isEqualTo(25.0);
        assertThat(resp.currentTemperature().fahrenheit()).isEqualTo((25.0 * 1.8) + 32);

        assertThat(resp.dailyForecast().date()).isEqualTo("2026-02-06");
        assertThat(resp.dailyForecast().max().celsius()).isEqualTo(30.0);
        assertThat(resp.dailyForecast().min().celsius()).isEqualTo(20.0);

        assertThat(resp.extendedForecast()).hasSize(2);
        assertThat(resp.extendedForecast().get(1).date()).isEqualTo("2026-02-07");
        assertThat(resp.extendedForecast().get(1).max().celsius()).isEqualTo(31.0);
        assertThat(resp.extendedForecast().get(1).min().celsius()).isEqualTo(21.0);

        assertThat(resp.fromCache()).isFalse();
        assertThat(resp.cachedAt()).isNull();
    }

    @Test
    void shouldUseMinSizeWhenDailyListsHaveDifferentSizes() {
        Location location = new Location("BR", "15000000", -20.0, -50.0);

        OpenMeteoResponse meteo = new OpenMeteoResponse(
                new OpenMeteoResponse.CurrentWeather(10.0),
                new OpenMeteoResponse.Daily(
                        List.of("2026-02-06", "2026-02-07", "2026-02-08"),
                        List.of(1.0, 2.0),
                        List.of(-1.0, -2.0, -3.0)
                )
        );

        var resp = mapper.toResponse(location, meteo);

        assertThat(resp.extendedForecast()).hasSize(2);
        assertThat(resp.extendedForecast().get(0).date()).isEqualTo("2026-02-06");
        assertThat(resp.extendedForecast().get(1).date()).isEqualTo("2026-02-07");
    }

    @Test
    void shouldThrowWhenInputIsNull() {
        Location location = new Location("BR", "15000000", -20.0, -50.0);

        assertThatThrownBy(() -> mapper.toResponse(location, null))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void shouldThrowWhenDailyIsNull() {
        Location location = new Location("BR", "15000000", -20.0, -50.0);

        OpenMeteoResponse meteo = new OpenMeteoResponse(
                new OpenMeteoResponse.CurrentWeather(10.0),
                null
        );

        assertThatThrownBy(() -> mapper.toResponse(location, meteo))
                .isInstanceOf(ResponseStatusException.class);
    }
}
