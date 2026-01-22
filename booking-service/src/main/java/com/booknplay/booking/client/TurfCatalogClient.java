package com.booknplay.booking.client;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
public class TurfCatalogClient {

    private final RestTemplate restTemplate;

    public TurfCatalogClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<TurfSummary> fetchApproved(Boolean indoor) {
        String url = "http://turf-service/api/v1/turfs/approved";
        if (indoor != null) {
            url += "?indoor=" + indoor;
        }
        ResponseEntity<List<TurfSummary>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<TurfSummary>>() {
                });
        return response.getBody();
    }
}

