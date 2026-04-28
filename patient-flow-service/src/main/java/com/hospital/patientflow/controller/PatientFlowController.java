package com.hospital.patientflow.controller;

import com.hospital.patientflow.model.AssignPatientBedRequest;
import com.hospital.patientflow.model.CreatePatientFlowRequest;
import com.hospital.patientflow.model.PatientFlow;
import com.hospital.patientflow.model.PatientFlowMetrics;
import com.hospital.patientflow.model.PlanDischargeRequest;
import com.hospital.patientflow.model.TransferPatientRequest;
import com.hospital.patientflow.service.PatientFlowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/patient-flows")
@Tag(name = "Patient Flow", description = "Pilotage des admissions, transferts et sorties")
public class PatientFlowController {

    private final PatientFlowService patientFlowService;

    public PatientFlowController(PatientFlowService patientFlowService) {
        this.patientFlowService = patientFlowService;
    }

    @GetMapping
    @Operation(summary = "Lister les trajectoires patient")
    public List<PatientFlow> listFlows() {
        return patientFlowService.listFlows();
    }

    @GetMapping("/metrics")
    @Operation(summary = "Consulter les indicateurs de flux patient")
    public PatientFlowMetrics metrics() {
        return patientFlowService.metrics();
    }

    @PostMapping
    @Operation(summary = "Creer une admission patient")
    public PatientFlow createAdmission(@Valid @RequestBody CreatePatientFlowRequest payload) {
        return patientFlowService.createAdmission(payload);
    }

    @PatchMapping("/{patientId}/assign-bed")
    @Operation(summary = "Affecter un lit a un patient")
    public Map<String, Object> assignBed(@PathVariable String patientId, @Valid @RequestBody AssignPatientBedRequest payload) {
        PatientFlow flow = patientFlowService.assignBed(patientId, payload);
        return Map.of(
                "patientId", flow.getPatientId(),
                "assignedBedId", flow.getAssignedBedId(),
                "currentWard", flow.getCurrentWard(),
                "status", flow.getStatus(),
                "message", "Lit affecte au patient"
        );
    }

    @PatchMapping("/{patientId}/transfer")
    @Operation(summary = "Transferer un patient vers un autre service")
    public Map<String, Object> transferPatient(@PathVariable String patientId, @Valid @RequestBody TransferPatientRequest payload) {
        PatientFlow flow = patientFlowService.transferPatient(patientId, payload);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("patientId", flow.getPatientId());
        response.put("targetWard", flow.getCurrentWard());
        response.put("assignedBedId", flow.getAssignedBedId());
        response.put("status", flow.getStatus());
        response.put("message", "Transfert en cours");
        return response;
    }

    @PatchMapping("/{patientId}/discharge-plan")
    @Operation(summary = "Planifier la sortie d'un patient")
    public Map<String, Object> planDischarge(@PathVariable String patientId, @Valid @RequestBody PlanDischargeRequest payload) {
        PatientFlow flow = patientFlowService.planDischarge(patientId, payload);
        return Map.of(
                "patientId", flow.getPatientId(),
                "plannedDate", flow.getExpectedDischargeDate(),
                "status", flow.getStatus(),
                "message", "Sortie planifiee"
        );
    }

    @PatchMapping("/{patientId}/discharge-complete")
    @Operation(summary = "Finaliser la sortie d'un patient")
    public Map<String, Object> completeDischarge(@PathVariable String patientId) {
        PatientFlow flow = patientFlowService.completeDischarge(patientId);
        return Map.of(
                "patientId", flow.getPatientId(),
                "status", flow.getStatus(),
                "message", "Sortie finalisee"
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    public org.springframework.http.ResponseEntity<Map<String, Object>> handleConflict(IllegalStateException exception) {
        return org.springframework.http.ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", exception.getMessage(), "date", LocalDate.now()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public org.springframework.http.ResponseEntity<Map<String, Object>> handleNotFound(IllegalArgumentException exception) {
        return org.springframework.http.ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", exception.getMessage(), "date", LocalDate.now()));
    }

    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public org.springframework.http.ResponseEntity<Map<String, Object>> handleValidation(org.springframework.web.bind.MethodArgumentNotValidException exception) {
        String errorMessage = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse("Requete invalide");
        return org.springframework.http.ResponseEntity.badRequest()
                .body(Map.of("error", errorMessage, "date", LocalDate.now()));
    }
}
