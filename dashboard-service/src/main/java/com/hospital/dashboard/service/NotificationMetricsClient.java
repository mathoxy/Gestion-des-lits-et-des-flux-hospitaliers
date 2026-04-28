package com.hospital.dashboard.service;

import com.hospital.dashboard.model.NotificationMetrics;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class NotificationMetricsClient {

    private final RestClient restClient;

    public NotificationMetricsClient(@Value("${services.notification-ops.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public NotificationMetrics metrics() {
        return restClient.get()
                .uri("/api/notifications/metrics")
                .retrieve()
                .body(NotificationMetrics.class);
    }
}
