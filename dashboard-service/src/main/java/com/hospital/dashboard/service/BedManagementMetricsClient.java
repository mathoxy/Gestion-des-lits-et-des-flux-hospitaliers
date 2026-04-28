package com.hospital.dashboard.service;

import com.hospital.dashboard.model.BedMetrics;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BedManagementMetricsClient {

    private final RestClient restClient;

    public BedManagementMetricsClient(@Value("${services.bed-management.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public BedMetrics metrics() {
        return restClient.get()
                .uri("/api/beds/metrics")
                .retrieve()
                .body(BedMetrics.class);
    }
}
