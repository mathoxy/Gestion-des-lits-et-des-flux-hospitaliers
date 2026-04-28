package com.hospital.dashboard.service;

import com.hospital.dashboard.model.CapacityForecast;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CapacityPredictionClient {

    private final RestClient restClient;

    public CapacityPredictionClient(@Value("${services.capacity-prediction.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public CapacityForecast forecast(long totalBeds, long occupiedBeds, long plannedAdmissions, long plannedDischarges) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/capacity/forecast")
                        .queryParam("totalBeds", totalBeds)
                        .queryParam("occupiedBeds", occupiedBeds)
                        .queryParam("plannedAdmissions", plannedAdmissions)
                        .queryParam("plannedDischarges", plannedDischarges)
                        .build())
                .retrieve()
                .body(CapacityForecast.class);
    }
}
