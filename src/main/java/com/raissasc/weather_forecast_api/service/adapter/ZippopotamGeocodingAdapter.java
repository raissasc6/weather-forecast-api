package com.raissasc.weather_forecast_api.service.adapter;

import com.raissasc.weather_forecast_api.client.geocoding.ZippopotamFeignClient;
import com.raissasc.weather_forecast_api.client.geocoding.ZippopotamResponse;
import com.raissasc.weather_forecast_api.model.Location;
import com.raissasc.weather_forecast_api.service.port.GeocodingPort;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ZippopotamGeocodingAdapter implements GeocodingPort {

    private static final Logger LOGGER = LoggerFactory.getLogger(ZippopotamGeocodingAdapter.class);

    private final ZippopotamFeignClient client;

    public ZippopotamGeocodingAdapter(ZippopotamFeignClient client) {
        this.client = client;
    }

    @Override
    public Location getLocation(String country, String zipcode) {
        ZippopotamResponse response = fetchGeocoding(country, zipcode);
        ZippopotamResponse.Place place = firstPlaceOrNotFound(response);

        double latitude = parseDoubleOrBadGateway(place.latitude(), "latitude");
        double longitude = parseDoubleOrBadGateway(place.longitude(), "longitude");

        return new Location(country, zipcode, latitude, longitude);
    }

    private ZippopotamResponse fetchGeocoding(String country, String zipcode) {
        try {
            return client.getByZip(country, zipcode);
        } catch (FeignException.NotFound e) {
            LOGGER.info(
                    "Zipcode not found in geocoding provider for country={} zipcode={}",
                    country, zipcode);
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Zipcode not found in geocoding",
                    e);
        } catch (Exception e) {
            LOGGER.error(
                    "Failed to call geocoding for country={} zipcode={}",
                    country, zipcode, e
            );
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Failed to call geocoding provider",
                    e);
        }
    }

    private ZippopotamResponse.Place firstPlaceOrNotFound(ZippopotamResponse response) {
        if (response == null || response.places() == null || response.places().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Zipcode not found in geocoding");
        }
        return response.places().get(0);
    }

    private double parseDoubleOrBadGateway(String value, String field) {
        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Geocoding returned an invalid " + field + ": " + value,
                    e
            );
        }
    }
}
