package com.raissasc.weather_forecast_api.support;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TemperatureConverterTest {

    private final TemperatureConverter converter = new TemperatureConverter();

    @Test
    void shouldConvertToFahrenheit() {
        var t = converter.fromCelsius(0.0);
        assertThat(t.celsius()).isEqualTo(0.0);
        assertThat(t.fahrenheit()).isEqualTo(32.0);
    }
}
