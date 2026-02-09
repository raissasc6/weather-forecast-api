package com.raissasc.weather_forecast_api.service.mapper;

import com.raissasc.weather_forecast_api.client.forecast.OpenMeteoResponse;
import com.raissasc.weather_forecast_api.model.DailyForecast;
import com.raissasc.weather_forecast_api.model.Location;
import com.raissasc.weather_forecast_api.model.Temperature;
import com.raissasc.weather_forecast_api.model.WeatherResponse;
import com.raissasc.weather_forecast_api.support.TemperatureConverter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Component
public class WeatherResponseMapper {

    private final TemperatureConverter converter;

    public WeatherResponseMapper(TemperatureConverter converter) {

        this.converter = converter;
    }

    public WeatherResponse toResponse(Location location, OpenMeteoResponse openMeteo) {
        validate(openMeteo);

        Temperature current = converter.fromCelsius(openMeteo.currentWeather().temperature());
        List<DailyForecast> extendedDailyForecast = mapDailyForecasts(openMeteo.daily());
        DailyForecast dailyForecast = todayForecast(extendedDailyForecast);

        return new WeatherResponse(current, dailyForecast, extendedDailyForecast, location, false, null);
    }

    private void validate(OpenMeteoResponse openMeteo) {
        if (openMeteo == null || openMeteo.currentWeather() == null || openMeteo.daily() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid response");
        }
        if (openMeteo.daily().time() == null || openMeteo.daily().max() == null || openMeteo.daily().min() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid daily forecast response from");
        }
    }

    private List<DailyForecast> mapDailyForecasts(OpenMeteoResponse.Daily daily) {
        List<String> dates = daily.time();
        List<Double> maxes = daily.max();
        List<Double> mins = daily.min();

        int count = Math.min(dates.size(), Math.min(maxes.size(), mins.size()));
        List<DailyForecast> listForecast = new ArrayList<>(count);

        for (int i = 0; i < count; i++) {
            listForecast.add(new DailyForecast(
                    dates.get(i),
                    converter.fromCelsius(maxes.get(i)),
                    converter.fromCelsius(mins.get(i))
            ));
        }

        return listForecast;
    }

    private DailyForecast todayForecast(List<DailyForecast> extendedForecast) {
        return extendedForecast.stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Daily forecast is missing"
                ));
    }
}
