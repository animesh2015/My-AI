package com.weather.mcp;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class WeatherTools {
    private final WeatherApiClient weatherApiClient;

    public WeatherTools(WeatherApiClient weatherApiClient) {
        this.weatherApiClient = weatherApiClient;
    }

    @Tool(description = "Get current weather conditions for a city, region, country, or latitude/longitude.")
    public String getCurrentWeather(
            @ToolParam(description = "Location name, postal code, or latitude,longitude") String location) {
        return weatherApiClient.currentWeather(location);
    }

    @Tool(description = "Get a daily and hourly weather forecast for a location, for 1 to 14 days.")
    public String getWeatherForecast(
            @ToolParam(description = "Location name, postal code, or latitude,longitude") String location,
            @ToolParam(description = "Number of forecast days, from 1 through 14") int days) {
        return weatherApiClient.forecast(location, days);
    }

    @Tool(description = "Search for locations matching a city or place name.")
    public String searchLocations(@ToolParam(description = "City or place name to search for") String query) {
        return weatherApiClient.searchLocations(query);
    }
}
