package com.raissasc.weather_forecast_api.support;

import com.raissasc.weather_forecast_api.model.Temperature;
import org.springframework.stereotype.Component;

@Component
public class TemperatureConverter {

    public Temperature fromCelsius(double celsius) {
        return new Temperature(celsius, toFahrenheit(celsius));
    }

    private double toFahrenheit(double celsius) {
        return (celsius * 1.8) + 32;
    }
}
