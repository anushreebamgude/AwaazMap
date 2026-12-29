
package com.awaazmap.app.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@RestController
public class WeatherController {

    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/api/weather")
    public Map<String, Object> getWeather(
            @RequestParam String location) {

        String geoUrl = UriComponentsBuilder
                .fromUriString("https://geocoding-api.open-meteo.com/v1/search")
                .queryParam("name", location)
                .queryParam("count", 1)
                .queryParam("language", "en")
                .queryParam("format", "json")
                .build()
                .toUriString();

        Map geo = restTemplate.getForObject(geoUrl, Map.class);

        if (geo == null || geo.get("results") == null) {
            throw new RuntimeException("Location not found");
        }

        Map place = (Map) ((java.util.List) geo.get("results")).get(0);

        double latitude = ((Number) place.get("latitude")).doubleValue();
        double longitude = ((Number) place.get("longitude")).doubleValue();

        String weatherUrl = UriComponentsBuilder
                .fromUriString("https://api.open-meteo.com/v1/forecast")
                .queryParam("latitude", latitude)
                .queryParam("longitude", longitude)
                .queryParam("current",
                        "temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m")
                .build()
                .toUriString();

        Map weather = restTemplate.getForObject(weatherUrl, Map.class);
        Map current = (Map) weather.get("current");

        return Map.of(
                "location", location,
                "temperature", current.get("temperature_2m"),
                "humidity", current.get("relative_humidity_2m"),
                "rainfall", current.get("precipitation"),
                "windSpeed", current.get("wind_speed_10m")
        );
    }
}
