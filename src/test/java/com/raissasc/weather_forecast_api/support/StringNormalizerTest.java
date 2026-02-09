package com.raissasc.weather_forecast_api.support;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StringNormalizerTest {

    private final StringNormalizer normalizer = new StringNormalizer();


    @Test
    void shouldUseDefaultWhenNull() {
        assertThat(normalizer.normalizeCountry(null)).isEqualTo("BR");
    }

    @Test
    void shouldUseDefaultWhenBlank() {
        assertThat(normalizer.normalizeCountry("   ")).isEqualTo("BR");
    }

    @Test
    void shouldTrimAndUppercase() {
        assertThat(normalizer.normalizeCountry(" br ")).isEqualTo("BR");
        assertThat(normalizer.normalizeCountry("us")).isEqualTo("US");
    }
}
