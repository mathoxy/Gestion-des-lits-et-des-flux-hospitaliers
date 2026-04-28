package com.hospital.bedmanagement.controller;

import com.hospital.bedmanagement.model.Bed;
import com.hospital.bedmanagement.model.AssignBedRequest;
import com.hospital.bedmanagement.model.BedMetrics;
import com.hospital.bedmanagement.service.BedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/beds")
@Tag(name = "Beds", description = "Gestion de l'etat et de l'affectation des lits")
public class BedController {

    private final BedService bedService;

    public BedController(BedService bedService) {
        this.bedService = bedService;
    }

    @GetMapping
    @Operation(summary = "Lister les lits")
    public List<Bed> listBeds() {
        return bedService.listBeds();
    }

    @PatchMapping("/{bedId}/assign")
    @Operation(summary = "Affecter ou reserver un lit")
    public Map<String, Object> assignBed(@PathVariable String bedId, @Valid @RequestBody AssignBedRequest request) {
        Bed bed = bedService.assignBed(bedId, request);
        return Map.of(
                "timestamp", LocalDateTime.now(),
                "bedId", bed.getId(),
                "patientId", bed.getCurrentPatientId(),
                "status", bed.getStatus(),
                "message", "Lit reserve pour le patient"
        );
    }

    @PatchMapping("/{bedId}/occupy")
    @Operation(summary = "Confirmer qu'un patient occupe le lit reserve")
    public Map<String, Object> occupyBed(@PathVariable String bedId) {
        Bed bed = bedService.occupyBed(bedId);
        return Map.of(
                "timestamp", LocalDateTime.now(),
                "bedId", bed.getId(),
                "patientId", bed.getCurrentPatientId(),
                "status", bed.getStatus(),
                "message", "Lit marque comme occupe"
        );
    }

    @PatchMapping("/{bedId}/release")
    @Operation(summary = "Liberer un lit et le placer en nettoyage")
    public Map<String, Object> releaseBed(@PathVariable String bedId) {
        Bed bed = bedService.releaseBed(bedId);
        return Map.of(
                "timestamp", LocalDateTime.now(),
                "bedId", bed.getId(),
                "status", bed.getStatus(),
                "message", "Lit libere puis transmis au nettoyage"
        );
    }

    @PatchMapping("/{bedId}/clean")
    @Operation(summary = "Marquer un lit comme nettoye et de nouveau disponible")
    public Map<String, Object> cleanBed(@PathVariable String bedId) {
        Bed bed = bedService.markAsClean(bedId);
        return Map.of(
                "timestamp", LocalDateTime.now(),
                "bedId", bed.getId(),
                "status", bed.getStatus(),
                "message", "Lit de nouveau disponible"
        );
    }

    @GetMapping("/available")
    @Operation(summary = "Lister les lits disponibles par service")
    public List<Bed> availableBeds(@RequestParam(required = false) String wardCode) {
        return bedService.availableBeds(wardCode);
    }

    @GetMapping("/metrics")
    @Operation(summary = "Consulter les indicateurs de capacite des lits")
    public BedMetrics metrics() {
        return bedService.metrics();
    }

    @ExceptionHandler(IllegalStateException.class)
    public org.springframework.http.ResponseEntity<Map<String, Object>> handleConflict(IllegalStateException exception) {
        return org.springframework.http.ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("timestamp", LocalDateTime.now(), "error", exception.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public org.springframework.http.ResponseEntity<Map<String, Object>> handleNotFound(IllegalArgumentException exception) {
        return org.springframework.http.ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("timestamp", LocalDateTime.now(), "error", exception.getMessage()));
    }

    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public org.springframework.http.ResponseEntity<Map<String, Object>> handleValidation(org.springframework.web.bind.MethodArgumentNotValidException exception) {
        String errorMessage = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse("Requete invalide");
        return org.springframework.http.ResponseEntity.badRequest()
                .body(Map.of("timestamp", LocalDateTime.now(), "error", errorMessage));
    }
}
