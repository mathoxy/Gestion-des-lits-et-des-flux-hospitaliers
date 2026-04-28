package com.hospital.dashboard.service;

import com.hospital.dashboard.model.PatientFlowMetrics;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PatientFlowMetricsClient {

    private final RestClient restClient;

    public PatientFlowMetricsClient(@Value("${services.patient-flow.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public PatientFlowMetrics metrics() {
        return restClient.get()
                .uri("/api/patient-flows/metrics")
                .retrieve()
                .body(PatientFlowMetrics.class);
    }
}
