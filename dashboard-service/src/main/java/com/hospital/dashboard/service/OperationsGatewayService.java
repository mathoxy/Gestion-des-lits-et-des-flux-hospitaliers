package com.hospital.dashboard.service;

import com.hospital.dashboard.model.BedMetrics;
import com.hospital.dashboard.model.CapacityForecast;
import com.hospital.dashboard.model.NotificationMetrics;
import com.hospital.dashboard.model.PatientFlowMetrics;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class OperationsGatewayService {

    private static final ParameterizedTypeReference<List<Map<String, Object>>> LIST_OF_MAPS = new ParameterizedTypeReference<>() {
    };

    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE = new ParameterizedTypeReference<>() {
    };

    private final RestClient bedClient;
    private final RestClient patientClient;
    private final RestClient notificationClient;
    private final RestClient capacityClient;

    public OperationsGatewayService(@Value("${services.bed-management.base-url}") String bedBaseUrl,
                                    @Value("${services.patient-flow.base-url}") String patientBaseUrl,
                                    @Value("${services.notification-ops.base-url}") String notificationBaseUrl,
                                    @Value("${services.capacity-prediction.base-url}") String capacityBaseUrl) {
        this.bedClient = RestClient.builder().baseUrl(bedBaseUrl).build();
        this.patientClient = RestClient.builder().baseUrl(patientBaseUrl).build();
        this.notificationClient = RestClient.builder().baseUrl(notificationBaseUrl).build();
        this.capacityClient = RestClient.builder().baseUrl(capacityBaseUrl).build();
    }

    public List<Map<String, Object>> beds() {
        return bedClient.get()
                .uri("/api/beds")
                .retrieve()
                .body(LIST_OF_MAPS);
    }

    public List<Map<String, Object>> patients() {
        return patientClient.get()
                .uri("/api/patient-flows")
                .retrieve()
                .body(LIST_OF_MAPS);
    }

    public List<Map<String, Object>> notifications() {
        return notificationClient.get()
                .uri("/api/notifications")
                .retrieve()
                .body(LIST_OF_MAPS);
    }

    public BedMetrics bedMetrics() {
        return bedClient.get()
                .uri("/api/beds/metrics")
                .retrieve()
                .body(BedMetrics.class);
    }

    public PatientFlowMetrics patientMetrics() {
        return patientClient.get()
                .uri("/api/patient-flows/metrics")
                .retrieve()
                .body(PatientFlowMetrics.class);
    }

    public NotificationMetrics notificationMetrics() {
        return notificationClient.get()
                .uri("/api/notifications/metrics")
                .retrieve()
                .body(NotificationMetrics.class);
    }

    public CapacityForecast capacityForecast(long totalBeds, long occupiedBeds, long plannedAdmissions, long plannedDischarges) {
        return capacityClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/capacity/forecast")
                        .queryParam("totalBeds", totalBeds)
                        .queryParam("occupiedBeds", occupiedBeds)
                        .queryParam("plannedAdmissions", plannedAdmissions)
                        .queryParam("plannedDischarges", plannedDischarges)
                        .build())
                .retrieve()
                .body(CapacityForecast.class);
    }

    public Map<String, Object> createAdmission(Map<String, Object> payload) {
        return patientClient.post()
                .uri("/api/patient-flows")
                .body(payload)
                .retrieve()
                .body(MAP_TYPE);
    }

    public Map<String, Object> assignBed(String patientId, Map<String, Object> payload) {
        return patientClient.patch()
                .uri("/api/patient-flows/{patientId}/assign-bed", patientId)
                .body(payload)
                .retrieve()
                .body(MAP_TYPE);
    }

    public Map<String, Object> transferPatient(String patientId, Map<String, Object> payload) {
        return patientClient.patch()
                .uri("/api/patient-flows/{patientId}/transfer", patientId)
                .body(payload)
                .retrieve()
                .body(MAP_TYPE);
    }

    public Map<String, Object> planDischarge(String patientId, Map<String, Object> payload) {
        return patientClient.patch()
                .uri("/api/patient-flows/{patientId}/discharge-plan", patientId)
                .body(payload)
                .retrieve()
                .body(MAP_TYPE);
    }

    public Map<String, Object> completeDischarge(String patientId) {
        return patientClient.patch()
                .uri("/api/patient-flows/{patientId}/discharge-complete", patientId)
                .retrieve()
                .body(MAP_TYPE);
    }

    public Map<String, Object> cleanBed(String bedId) {
        return bedClient.patch()
                .uri("/api/beds/{bedId}/clean", bedId)
                .retrieve()
                .body(MAP_TYPE);
    }

    public Map<String, Object> updateNotificationStatus(Long notificationId, String status) {
        return notificationClient.patch()
                .uri(uriBuilder -> uriBuilder.path("/api/notifications/{id}/status")
                        .queryParam("status", status)
                        .build(notificationId))
                .retrieve()
                .body(MAP_TYPE);
    }

    public Map<String, Object> createNotification(Map<String, Object> payload) {
        return notificationClient.post()
                .uri("/api/notifications")
                .body(payload)
                .retrieve()
                .body(MAP_TYPE);
    }
}
