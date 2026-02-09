package com.raissasc.weather_forecast_api.service.port;

import com.raissasc.weather_forecast_api.client.forecast.OpenMeteoResponse;

public interface ForecastPort {
    OpenMeteoResponse getForecast(double latitude, double longitude);
}
