package com.gb.weatherapi.controller;

import com.gb.weatherapi.service.WeatherService;
import io.github.bucket4j.Bucket;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static java.time.Duration.ofMinutes;

@RestController
@RequestMapping("/weather")
@Tag(name = "Weather API", description = "Endpoints for current weather and forecast")
public class WeatherController {

    private final WeatherService weatherService;
    private final Bucket currentWeatherBucket;
    private final Bucket forecastBucket;

    public WeatherController(WeatherService weatherService) {
        this.currentWeatherBucket = Bucket.builder()
                .addLimit(limit -> limit.capacity(100).refillGreedy(100, ofMinutes(1)))
                .build();
        this.forecastBucket = Bucket.builder()
                .addLimit(limit -> limit.capacity(100).refillGreedy(100, ofMinutes(1)))
                .build();
        this.weatherService = weatherService;
    }

    @GetMapping("/current")
    @Operation(summary = "Get current weather", description = "Returns current weather for a given city.")
    public ResponseEntity<?> getCurrentWeather(
            @RequestParam(name = "location") String location
    ) {
        if (!currentWeatherBucket.tryConsume(1)) {
            var response = HttpStatus.TOO_MANY_REQUESTS.value();
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS.value()).body(response);
        }
        return weatherService.getCurrentWeather(location);
    }

    @GetMapping("/forecast")
    @Operation(summary = "Get weather forecast", description = "Returns weather forecast for a given city and number of days.")
    public ResponseEntity<?> getWeatherForecast(
            @RequestParam(name = "location") String location,
            @RequestParam(name = "days") Integer days
    ) {
        if (!forecastBucket.tryConsume(1)) {
            var response = HttpStatus.TOO_MANY_REQUESTS.value();
            return ResponseEntity.status(response).body(response);
        }
        return weatherService.getWeatherForecast(location, days);
    }
}
