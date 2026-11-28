package com.weather.mcp;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class WeatherApiClient {
    private static final String API_BASE_URL = "https://api.weatherapi.com/v1";

    private final String apiKey;
    private final HttpClient httpClient;
    private final String baseUrl;

    @Autowired
    public WeatherApiClient(@Value("${weatherapi.api-key:}") String apiKey) {
        this(apiKey, HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build(), API_BASE_URL);
    }

    WeatherApiClient(String apiKey, HttpClient httpClient, String baseUrl) {
        this.apiKey = apiKey;
        this.httpClient = httpClient;
        this.baseUrl = baseUrl;
    }

    public String currentWeather(String location) {
        return get("current.json", location);
    }

    public String forecast(String location, int days) {
        if (days < 1 || days > 14) {
            throw new IllegalArgumentException("Forecast days must be between 1 and 14.");
        }
        return get("forecast.json", location, "&days=" + days);
    }

    public String searchLocations(String query) {
        return get("search.json", query);
    }

    private String get(String endpoint, String location) {
        return get(endpoint, location, "");
    }

    private String get(String endpoint, String location, String additionalParameters) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "WeatherAPI key is not configured. Set the WEATHERAPI_KEY environment variable.");
        }
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Location must not be blank.");
        }

        URI uri = URI.create(baseUrl + "/" + endpoint
                + "?key=" + encode(apiKey)
                + "&q=" + encode(location)
                + additionalParameters);
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException(
                        "WeatherAPI request failed with HTTP " + response.statusCode() + ": " + response.body());
            }
            return response.body();
        } catch (IOException e) {
            throw new IllegalStateException("WeatherAPI request failed: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("WeatherAPI request was interrupted.", e);
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
