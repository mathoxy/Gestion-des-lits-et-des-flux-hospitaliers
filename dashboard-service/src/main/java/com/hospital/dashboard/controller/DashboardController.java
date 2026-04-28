package com.hospital.dashboard.controller;

import com.hospital.dashboard.model.DashboardOverview;
import com.hospital.dashboard.model.DashboardSummary;
import com.hospital.dashboard.service.DashboardService;
import com.hospital.dashboard.service.OperationsGatewayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Vue agregee des indicateurs temps reel")
public class DashboardController {

    private final DashboardService dashboardService;
    private final OperationsGatewayService operationsGatewayService;

    public DashboardController(DashboardService dashboardService, OperationsGatewayService operationsGatewayService) {
        this.dashboardService = dashboardService;
        this.operationsGatewayService = operationsGatewayService;
    }

    @GetMapping("/overview")
    @Operation(summary = "Consulter la vue consolidee pour l'interface")
    public DashboardOverview overview() {
        return dashboardService.overview();
    }

    @GetMapping("/operations/beds")
    @Operation(summary = "Lister les lits")
    public List<Map<String, Object>> beds() {
        return operationsGatewayService.beds();
    }

    @GetMapping("/operations/patients")
    @Operation(summary = "Lister les patients")
    public List<Map<String, Object>> patients() {
        return operationsGatewayService.patients();
    }

    @GetMapping("/operations/notifications")
    @Operation(summary = "Lister les alertes operationnelles")
    public List<Map<String, Object>> notifications() {
        return operationsGatewayService.notifications();
    }

    @GetMapping("/summary")
    @Operation(summary = "Consulter les KPI operationnels")
    public DashboardSummary summary() {
        return dashboardService.summary();
    }

    @PostMapping("/operations/patients")
    @Operation(summary = "Creer une admission patient depuis l'interface")
    public Map<String, Object> createAdmission(@RequestBody Map<String, Object> payload) {
        return operationsGatewayService.createAdmission(payload);
    }

    @PatchMapping("/operations/patients/{patientId}/assign-bed")
    @Operation(summary = "Affecter un lit a un patient depuis l'interface")
    public Map<String, Object> assignBed(@PathVariable String patientId, @RequestBody Map<String, Object> payload) {
        return operationsGatewayService.assignBed(patientId, payload);
    }

    @PatchMapping("/operations/patients/{patientId}/transfer")
    @Operation(summary = "Transferer un patient depuis l'interface")
    public Map<String, Object> transferPatient(@PathVariable String patientId, @RequestBody Map<String, Object> payload) {
        return operationsGatewayService.transferPatient(patientId, payload);
    }

    @PatchMapping("/operations/patients/{patientId}/discharge-plan")
    @Operation(summary = "Planifier une sortie depuis l'interface")
    public Map<String, Object> planDischarge(@PathVariable String patientId, @RequestBody Map<String, Object> payload) {
        return operationsGatewayService.planDischarge(patientId, payload);
    }

    @PatchMapping("/operations/patients/{patientId}/discharge-complete")
    @Operation(summary = "Finaliser une sortie depuis l'interface")
    public Map<String, Object> completeDischarge(@PathVariable String patientId) {
        return operationsGatewayService.completeDischarge(patientId);
    }

    @PatchMapping("/operations/beds/{bedId}/clean")
    @Operation(summary = "Marquer un lit comme nettoye depuis l'interface")
    public Map<String, Object> cleanBed(@PathVariable String bedId) {
        return operationsGatewayService.cleanBed(bedId);
    }

    @PatchMapping("/operations/notifications/{notificationId}/status")
    @Operation(summary = "Mettre a jour le statut d'une alerte depuis l'interface")
    public Map<String, Object> updateNotificationStatus(@PathVariable Long notificationId, @RequestBody Map<String, Object> payload) {
        return operationsGatewayService.updateNotificationStatus(notificationId, String.valueOf(payload.get("status")));
    }

    @PostMapping("/operations/notifications")
    @Operation(summary = "Creer une alerte manuelle depuis l'interface")
    public Map<String, Object> createNotification(@RequestBody Map<String, Object> payload) {
        return operationsGatewayService.createNotification(payload);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(org.springframework.web.client.RestClientResponseException.class)
    public org.springframework.http.ResponseEntity<Map<String, Object>> handleClientResponse(org.springframework.web.client.RestClientResponseException exception) {
        return org.springframework.http.ResponseEntity.status(exception.getStatusCode())
                .body(Map.of("error", exception.getResponseBodyAsString().isBlank() ? exception.getMessage() : exception.getResponseBodyAsString()));
    }
}
