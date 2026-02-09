package com.raissasc.weather_forecast_api.client.geocoding;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record ZippopotamResponse(
        @JsonProperty("country") String country,
        @JsonProperty("places") List<Place> places
) {
    public record Place(
            @JsonProperty("post code") String zipCode,
            @JsonProperty("latitude") String latitude,
            @JsonProperty("longitude") String longitude
    ) {}
}