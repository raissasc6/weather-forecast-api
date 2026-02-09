# Weather Forecast API (Spring Boot)

A small **Weather Forecast API** that returns weather data based on a **zipcode/CEP**, including:
- **current temperature**
- **today’s max/min**
- **extended daily forecast**
- **cache metadata** (`fromCache`, `cachedAt`)
- All temperature values are returned in **Celsius and Fahrenheit**

---

## Stack

- Java 17
- Spring Boot 4.x (Provides auto-configuration, a consistent project structure, and fast setup for a production-like API (web, validation, caching, testing))
- Spring Web (Used to expose the REST endpoint (`GET /weather-forecast`) and handle params, json and http response handling)
- Spring Cache + Caffeine (Chosen as the cache engine because it is fast and memory-efficient and no infra dependency)
- Spring Cloud OpenFeign (Used to call external providers via typed interfaces instead of manual)
- Springdoc OpenAPI (Automatically generates OpenAPI documentation and provides Swagger UI)

---

## Approach

High-level flow:

1. **Normalize input** (`country`, `zipcode`) to ensure consistent behavior and stable cache keys.
2. **Cache lookup** using a deterministic key (`{COUNTRY}:{ZIP}`) to avoid repeated external calls.
3. On cache miss:
    - Call a **geocoding provider** to convert zipcode → latitude/longitude.
    - Call a **weather provider** to fetch current and daily forecast.
    - Map provider DTOs into the API response model, including conversion to Fahrenheit.
4. Attach cache metadata (`fromCache`, `cachedAt`) to the response.

---


## Response Model

All temperatures are returned as the example:

```json
{
  "currentTemperature": { "celsius": 21.9, "fahrenheit": 71.42 },
  "dailyForecast": {
    "date": "2026-02-06",
    "max": { "celsius": 24.3, "fahrenheit": 75.74000000000001 },
    "min": { "celsius": 21.1, "fahrenheit": 69.98 }
  },
  "extendedForecast": [
    { "date": "2026-02-06", "max": { "celsius": 24.3, "fahrenheit": 75.74000000000001 }, "min": { "celsius": 21.1, "fahrenheit": 69.98} },
    { "date": "2026-02-07", "max": { "celsius": 24.8, "fahrenheit": 76.64 }, "min": { "celsius": 20.9, "fahrenheit": 69.6 } },
     { "date": "2026-02-08", "max": { "celsius": 27.9, "fahrenheit": 82.22 }, "min": { "celsius": 21.5, "fahrenheit": 70.7 } }
  ],
  "location": { "country": "BR", "zipCode": "15000-000", "latitude": -20.4801, "longitude": -50.0127 },
  "fromCache": false,
  "cachedAt": "2026-02-06T12:00:00Z"
}
```
---
## Challenges
### Geocoding provider selection
Finding providers without API keys (especially for Brazilian CEPs) was a key challenge.
Many free geocoding APIs do not support Brazilian CEPs reliably or only return city-level data.

### Forecast provider response
Daily forecasts are returned as parallel arrays (time, max, min) that must be aligned by index.

---

## Decisions
### Project Bootstrap
This project was initially generated using **Spring Initializr** because it is the most practical way to quickly bootstrap a Spring Boot application with the required dependencies.

###  Providers (No API Keys)
The application uses two free providers **without API keys**:
1) **Zippopotam api for geocoding**: zipcode → latitude/longitude.
Selected because it supports many zipcodes, including Brazilian formats (with limitations depending on CEP granularity).
2) **OpenMeteo api for weather forecast**: latitude/longitude → forecast (current + daily max/min).
Selected because it requires no API key and provides all the fields needed

###  Weather Response
The API returns temperatures in celsius and fahrenheit because celsius is commonly used in Brazil and fahrenheit in the US.
Conversion formula used: °F = (°C × 1.8) + 32

### Cache strategy (Caffeine)
External provider calls are the slowest part of the request.
The cache is bounded and uses a TTL to avoid unbounded memory growth.
- Cache provider: **Caffeine**
- TTL: **15 minutes**
- Max entries: **5,000**
- Cache name: `weatherByZipCode`

The API response includes:
- `fromCache`: `true|false`
- `cachedAt`: timestamp in UTC (`Instant`)

### HTTP error mapping
- **404** when a zipcode cannot be resolved in the geocoding provider
- **502 (Bad Gateway)** when an upstream provider fails or returns invalid data

### Code organization
The code follows separation of concerns:
- **Controller**: HTTP boundary
- **Service**: orchestration/use case
- **Ports**: interfaces for external dependencies (geocoding/forecast)
- **Adapters**: implementations calling external providers (Feign)
- **Mapper**: provider DTO → API model
- **Repository**: cache storage wrapper
- **Support**: pure utilities (normalization, conversion)

---

## API

### `GET /weather-forecast`

**Query params**
- `zipcode` (required), `15000-000` or `90210`
- `country` (optional, default `BR`), `BR`, `US`

**Examples**
```bash
# Brazil (country defaults to BR)
curl "http://localhost:8080/weather-forecast?zipcode=15000-000"

# US
curl "http://localhost:8080/weather-forecast?zipcode=90210&country=US"
```

---
## Next Steps
**Provider flexibility**
- Support multiple geocoding providers (fallback strategy) for better CEP coverage in Brazil.

**Rounding/formatting for temperatures**
- Round Fahrenheit values to a fixed number of decimals to avoid long floating-point tails.

**Make cache configuration configurable**
- Move TTL and max entries to `application` (`@ConfigurationProperties`) so it can be tuned without code changes.
   