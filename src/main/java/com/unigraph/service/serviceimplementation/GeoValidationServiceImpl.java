package com.unigraph.service.serviceimplementation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.unigraph.exception.InvalidCityException;
import com.unigraph.service.service.GeoResult;
import com.unigraph.service.service.GeoValidationService;
import com.unigraph.service.service.RestApiService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
public class GeoValidationServiceImpl implements GeoValidationService {

    private final RestApiService restApiService;
    private final ObjectMapper objectMapper;

    @Value("${api.ninjas.key}")
    private String apiKey;

    private static final String GEO_API_URL = "https://api.api-ninjas.com/v1/city?name=";

    public GeoValidationServiceImpl( RestApiService restApiService, ObjectMapper objectMapper) {
        this.restApiService = restApiService;
        this.objectMapper = objectMapper;
    }
    //generic rest templete
    @Override
    public GeoResult validateAndExtract(String cityName) {
        try {
            // Step A — Build request with API key in header
            String url = GEO_API_URL + cityName;
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Api-Key", apiKey);
            HttpEntity<Void> request = new HttpEntity<>(headers);
            String rawJson = restApiService.get(url, headers);
//            String rawJson = response.getBody();
            // Step C — Parse response
            JsonNode root = objectMapper.readTree(rawJson);
            // Step D — api-ninjas returns an ARRAY — check if empty
            if (!root.isArray() || root.size() == 0) {
                throw new InvalidCityException(cityName);
            }
            // Step E — Extract fields from first result
            JsonNode cityNode = root.get(0);
            String region = cityNode.path("state").asText(null);
            Double lat    = cityNode.path("latitude").asDouble();
            Double lon    = cityNode.path("longitude").asDouble();
            return new GeoResult(region, lat, lon);

        } catch (InvalidCityException e) {
            // Re-throw — this is intentional, not an error
            throw e;
        } catch (RestClientException e) {
            System.err.println("Geo API call failed: " + e.getMessage());
            throw new InvalidCityException(cityName);
        } catch (Exception e) {
            System.err.println("Failed to parse Geo API response: " + e.getMessage());
            throw new InvalidCityException(cityName);
        }
    }
}