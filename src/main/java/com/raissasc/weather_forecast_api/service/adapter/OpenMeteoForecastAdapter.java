package com.raissasc.weather_forecast_api.service.adapter;

import com.raissasc.weather_forecast_api.client.forecast.OpenMeteoFeignClient;
import com.raissasc.weather_forecast_api.client.forecast.OpenMeteoResponse;
import com.raissasc.weather_forecast_api.service.port.ForecastPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class OpenMeteoForecastAdapter implements ForecastPort {

    private static final Logger LOGGER = LoggerFactory.getLogger(OpenMeteoForecastAdapter.class);

    private static final int FORECAST_DAYS = 7;
    private static final String DAILY_INFO = "temperature_2m_max,temperature_2m_min";
    private static final String TZ = "auto";

    private final OpenMeteoFeignClient client;

    public OpenMeteoForecastAdapter(OpenMeteoFeignClient client) {

        this.client = client;
    }

    @Override
    public OpenMeteoResponse getForecast(double lat, double lon) {
        try {
            return client.getForecast(lat, lon, true, DAILY_INFO, TZ, FORECAST_DAYS);
        } catch (Exception e) {
            LOGGER.error("Failed to call weather forecast for lat={} lon={}",
                    lat, lon, e
            );
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Failed to call weather forecast", e);
        }
    }
}
