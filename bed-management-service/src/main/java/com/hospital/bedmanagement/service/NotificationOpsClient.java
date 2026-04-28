package com.hospital.bedmanagement.service;

import com.hospital.bedmanagement.model.NotificationRequest;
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
            // The bed workflow remains available even if notifications are temporarily unavailable.
        }
    }

    public void resolveCleaningAlerts(String bedId) {
        try {
            restClient.patch()
                    .uri(uriBuilder -> uriBuilder.path("/api/notifications/resolve-by-reference")
                            .queryParam("bedId", bedId)
                            .queryParam("type", "CLEANING")
                            .build())
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ignored) {
            // Best-effort cleanup for operational alerts.
        }
    }
}
