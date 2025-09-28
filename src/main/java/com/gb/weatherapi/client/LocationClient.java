package com.gb.weatherapi.client;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class LocationClient {

    private final RestClient restClient;
    private final String apiKey;

    public LocationClient(
            RestClient.Builder restClientBuilder,
            @Value("${google.maps.apikey}") String apiKey
    ) {
        System.out.println("apiKey = " + apiKey);
        this.apiKey = apiKey;
        this.restClient = restClientBuilder
                .baseUrl("https://maps.googleapis.com/maps/api/place/autocomplete/json")
                .build();
    }

    /**
     * Fetches location autocomplete suggestions from Google Maps Place
     * Autocomplete API.
     * * @param searchText The text to search for locations.
     *
     * @return The JSON response from the Google Maps API.
     */
    public JsonNode searchLocations(final String searchText) {
        return restClient.get()
                .uri("?input={searchText}&key={apiKey}", searchText, apiKey)
                .retrieve()
                .body(JsonNode.class);
    }
}