package com.gb.weatherapi.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.gb.weatherapi.client.LocationClient;
import com.gb.weatherapi.dto.ErrorResponse;
import com.gb.weatherapi.dto.LocationSearchResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Slf4j
@Service
@AllArgsConstructor
public class LocationService {

    private final LocationClient locationRestClient;

    public ResponseEntity<?> getLocations(
            final String searchText
    ) {
        try {
            JsonNode responseNode = locationRestClient.searchLocations(searchText);

            List<String> locations = new ArrayList<>();
            JsonNode predictionsNode = responseNode.path("predictions");

            if (predictionsNode.isArray()) {
                locations = StreamSupport.stream(predictionsNode.spliterator(), false)
                        .map(prediction -> prediction.path("description").asText())
                        .filter(description -> !description.isEmpty())
                        .collect(Collectors.toList());
            }

            LocationSearchResponse result = new LocationSearchResponse(locations);
            log.info("Location search for: {}", searchText);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error searching locations: {}", e.getMessage());
            var errorResponse = new ErrorResponse(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
