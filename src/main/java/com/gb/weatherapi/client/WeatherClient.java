package com.gb.weatherapi.client;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class WeatherClient {

    private final RestClient restClient;
    private final String apiKey;

    public WeatherClient(
            RestClient.Builder restClientBuilder,
            @Value("${open.weather.apikey}") String apiKey
    ) {
        System.out.println("apiKey = " + apiKey);
        this.apiKey = apiKey;
        this.restClient = restClientBuilder
                .baseUrl("https://api.openweathermap.org/data/2.5")
                .build();
    }

    /**
     * Fetches current weather data for a given city from OpenWeatherMap. The
     * API key is added by the interceptor.
     *
     * @param city The city name (e.g., "London")
     * @return A Map representing the JSON response
     */
    public JsonNode getCurrentWeather(
            final String city
    ) {
        return restClient.get()
                .uri("/weather?q={city}&appid={appid}", city, apiKey)
                .retrieve()
                .body(JsonNode.class);
    }

    /**
     * Fetches a 5-day weather forecast (3-hour steps) for a city. The standard
     * free API provides 5 days of data in 3-hour steps.
     *
     * @param city The city name
     * @return A Map representing the JSON forecast response
     */
    public JsonNode getWeatherForecast(
            final String city,
            final Integer cnt
    ) {
        var steps = cnt == 0 ? 8 : cnt; // Here the 8 is for one day
        return restClient.get()
                .uri("/forecast?q={city}&cnt={cnt}&appid={appid}", city, steps, apiKey)
                .retrieve()
                .body(JsonNode.class);
    }
}

