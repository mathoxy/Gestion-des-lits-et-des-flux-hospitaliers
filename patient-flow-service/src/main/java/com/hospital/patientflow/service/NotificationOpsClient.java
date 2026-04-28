package com.hospital.patientflow.service;

import com.hospital.patientflow.model.NotificationRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class NotificationOpsClient {

    private final RestClient restClient;

    public NotificationOpsClient(@Value("${services.notification-ops.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public void createNotification(NotificationRequest request) {
        try {
            restClient.post()
                    .uri("/api/notifications")
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ignored) {
            // Operational notifications are best effort and must not block patient care workflows.
        }
    }
}
