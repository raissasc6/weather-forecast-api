package com.raissasc.weather_forecast_api.service;

import com.raissasc.weather_forecast_api.client.forecast.OpenMeteoResponse;
import com.raissasc.weather_forecast_api.helper.TestHelper;
import com.raissasc.weather_forecast_api.model.Location;
import com.raissasc.weather_forecast_api.model.WeatherResponse;
import com.raissasc.weather_forecast_api.service.cache.WeatherCacheService;
import com.raissasc.weather_forecast_api.service.mapper.WeatherResponseMapper;
import com.raissasc.weather_forecast_api.service.port.ForecastPort;
import com.raissasc.weather_forecast_api.service.port.GeocodingPort;
import com.raissasc.weather_forecast_api.support.StringNormalizer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class WeatherForecastServiceTest {

    @Mock
    private StringNormalizer stringNormalizer;

    @Mock
    private WeatherCacheService cacheService;

    @Mock
    private GeocodingPort geocoding;

    @Mock
    private ForecastPort forecast;

    @Mock
    private WeatherResponseMapper mapper;

    @InjectMocks
    private WeatherForecastService service;

    @Test
    void shouldNormalizeCountryAndReturnForecast() {
        String zipcode = "15000-000";
        String countryInput = "br";
        String normalizedCountry = "BR";
        String cacheKey = normalizedCountry + ":" + zipcode;
        double lat = -20.0;
        double lon = -50.0;

        when(stringNormalizer.normalizeCountry(countryInput)).thenReturn(normalizedCountry);

        Location location = new Location(normalizedCountry, zipcode, lat, lon);
        when(geocoding.getLocation(normalizedCountry, zipcode)).thenReturn(location);

        OpenMeteoResponse forecastResponse = mock(OpenMeteoResponse.class);
        when(forecast.getForecast(lat, lon)).thenReturn(forecastResponse);

        WeatherResponse mockResponse = TestHelper.mockWeatherResponse(false, null);
        when(mapper.toResponse(location, forecastResponse)).thenReturn(mockResponse);

        ArgumentCaptor<Supplier<WeatherResponse>> supplierCaptor = ArgumentCaptor.forClass(Supplier.class);
        when(cacheService.getOrCompute(eq(cacheKey), supplierCaptor.capture())).thenReturn(mockResponse);

        WeatherResponse result = service.getWeatherForecast(zipcode, countryInput);
        assertThat(result).isSameAs(mockResponse);

        WeatherResponse supplierComputed = supplierCaptor.getValue().get();
        assertThat(supplierComputed).isSameAs(mockResponse);
        verify(cacheService).getOrCompute(eq(cacheKey), any());
        verify(stringNormalizer).normalizeCountry(countryInput);
        verify(geocoding).getLocation(normalizedCountry, zipcode);
        verify(forecast).getForecast(lat, lon);
        verify(mapper).toResponse(location, forecastResponse);
    }
}
