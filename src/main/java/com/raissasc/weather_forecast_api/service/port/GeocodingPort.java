package com.raissasc.weather_forecast_api.service.port;

import com.raissasc.weather_forecast_api.model.Location;

public interface GeocodingPort {
    Location getLocation(String country, String zipcode);
}