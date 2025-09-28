package com.gb.weatherapi.controller;

import com.gb.weatherapi.service.LocationService;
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
@RequestMapping("/location")
@Tag(name = "Location API", description = "Endpoints for location search")
public class LocationController {

    private final LocationService locationService;
    private final Bucket locationBucket;

    public LocationController(LocationService locationService) {
        this.locationBucket = Bucket.builder()
                .addLimit(limit -> limit.capacity(100).refillGreedy(100, ofMinutes(1)))
                .build();
        this.locationService = locationService;
    }

    @GetMapping("/search")
    @Operation(summary = "Search locations", description = "Returns a list of locations matching the query.")
    public ResponseEntity<?> getLocations(
            @RequestParam(name = "searchText", required = false) String searchText
    ) {
        if (!locationBucket.tryConsume(1)) {
            var response = HttpStatus.TOO_MANY_REQUESTS.value();
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS.value()).body(response);
        }
        return locationService.getLocations(searchText);
    }
}
