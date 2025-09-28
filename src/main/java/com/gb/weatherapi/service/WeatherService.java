package com.gb.weatherapi.service;

import com.gb.weatherapi.client.WeatherClient;
import com.gb.weatherapi.dto.CurrentWeatherResponse;
import com.gb.weatherapi.dto.ForecastResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class WeatherService {

    private static final String CURRENT_CACHE_PREFIX = "weather:current:";
    private static final String FORECAST_CACHE_PREFIX = "weather:forecast:";
    private static final Duration CACHE_TTL = Duration.ofMinutes(10);

    private final WeatherClient weatherClient;
    private final RedisTemplate<String, Object> redisTemplate;

    public ResponseEntity<CurrentWeatherResponse> getCurrentWeather(
            final String location
    ) {
        String cacheKey = CURRENT_CACHE_PREFIX + location.toLowerCase();
        ValueOperations<String, Object> ops = redisTemplate.opsForValue();
        try {
            Object cached = ops.get(cacheKey);
            if (cached instanceof CurrentWeatherResponse cache) {
                log.info("Cache hit for current weather: {}", location);
                return ResponseEntity.ok(cache);
            }
            // Fetch from WeatherClient
            var weatherJson = weatherClient.getCurrentWeather(location);
            if (weatherJson == null || weatherJson.get("main") == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }
            int temp = weatherJson.get("main").get("temp").asInt();
            CurrentWeatherResponse response = new CurrentWeatherResponse(location, temp, List.of("OpenWeatherMap"));
            ops.set(cacheKey, response, CACHE_TTL);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error fetching current weather for {}: {}", location, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    public ResponseEntity<ForecastResponse> getWeatherForecast(
            final String location,
            final Integer days
    ) {
        String cacheKey = FORECAST_CACHE_PREFIX + location.toLowerCase() + ":" + days;
        ValueOperations<String, Object> ops = redisTemplate.opsForValue();
        try {
            Object cached = ops.get(cacheKey);
            if (cached instanceof ForecastResponse cache) {
                log.info("Cache hit for forecast: {} days for {}", days, location);
                return ResponseEntity.ok(cache);
            }
            // Fetch from WeatherClient
            var forecastJson = weatherClient.getWeatherForecast(location, days);
            if (forecastJson == null || forecastJson.get("list") == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }
            List<Integer> forecastTemps = new ArrayList<>();
            for (int i = 0; i < forecastJson.get("list").size() && i < days * 8; i++) {
                var entry = forecastJson.get("list").get(i);
                if (entry.has("main") && entry.get("main").has("temp")) {
                    forecastTemps.add(entry.get("main").get("temp").asInt());
                }
            }
            ForecastResponse response = new ForecastResponse(location, days, forecastTemps, List.of("OpenWeatherMap"));
            ops.set(cacheKey, response, CACHE_TTL);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error fetching forecast for {}: {}", location, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
}
