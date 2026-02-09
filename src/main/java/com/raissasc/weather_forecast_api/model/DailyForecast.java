package com.raissasc.weather_forecast_api.model;

public record DailyForecast (
    String date,
    Temperature max,
    Temperature min
){}
