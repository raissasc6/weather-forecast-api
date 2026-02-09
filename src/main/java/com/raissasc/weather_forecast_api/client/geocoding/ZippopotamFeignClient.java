package com.raissasc.weather_forecast_api.client.geocoding;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Component
@FeignClient(
        name = "zippopotamClient",
        url = "${clients.zippopotam.base-url}"
)
public interface ZippopotamFeignClient {
    @GetMapping(value = "/{country}/{zip}", headers = "Accept=application/json")
    ZippopotamResponse getByZip(@PathVariable("country") String country,
                                @PathVariable("zip") String zip);
}
