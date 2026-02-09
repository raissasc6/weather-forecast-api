package com.raissasc.weather_forecast_api.controller;

import com.raissasc.weather_forecast_api.model.WeatherResponse;
import com.raissasc.weather_forecast_api.service.WeatherForecastService;
import com.raissasc.weather_forecast_api.helper.TestHelper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(controllers = WeatherForecastController.class)
class WeatherForecastControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private WeatherForecastService weatherService;

    @Test
    void getWeatherUsingDefaultCountry() throws Exception {
        WeatherResponse response = TestHelper.mockWeatherResponse(false, null);

        when(weatherService.getWeatherForecast("15000-000", "BR")).thenReturn(response);

        mvc.perform(get("/weather-forecast")
                        .param("zipcode", "15000-000")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location.country").value("BR"));

        verify(weatherService).getWeatherForecast("15000-000", "BR");
    }
}
