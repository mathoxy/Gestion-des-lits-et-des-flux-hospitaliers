package com.hospital.patientflow.service;

import com.hospital.patientflow.model.BedAssignmentRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BedManagementClient {

    private final RestClient restClient;

    public BedManagementClient(@Value("${services.bed-management.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public void assignBed(String bedId, BedAssignmentRequest request) {
        restClient.patch()
                .uri("/api/beds/{bedId}/assign", bedId)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    public void occupyBed(String bedId) {
        restClient.patch()
                .uri("/api/beds/{bedId}/occupy", bedId)
                .retrieve()
                .toBodilessEntity();
    }

    public void releaseBed(String bedId) {
        restClient.patch()
                .uri("/api/beds/{bedId}/release", bedId)
                .retrieve()
                .toBodilessEntity();
    }
}
