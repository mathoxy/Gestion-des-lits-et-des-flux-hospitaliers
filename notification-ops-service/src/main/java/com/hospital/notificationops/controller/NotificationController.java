package com.hospital.notificationops.controller;

import com.hospital.notificationops.model.CreateNotificationRequest;
import com.hospital.notificationops.model.NotificationAlert;
import com.hospital.notificationops.model.NotificationMetrics;
import com.hospital.notificationops.model.NotificationStatus;
import com.hospital.notificationops.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notification Ops", description = "Alertes operationnelles pour nettoyage et transport")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    @Operation(summary = "Lister les alertes ouvertes ou historiques")
    public List<NotificationAlert> listNotifications(@RequestParam(required = false) String status) {
        return notificationService.listNotifications(status);
    }

    @GetMapping("/metrics")
    @Operation(summary = "Consulter les indicateurs du backlog operationnel")
    public NotificationMetrics metrics() {
        return notificationService.metrics();
    }

    @PostMapping
    @Operation(summary = "Creer une alerte operationnelle")
    public NotificationAlert createNotification(@Valid @RequestBody CreateNotificationRequest payload) {
        return notificationService.createNotification(payload);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Mettre a jour le statut d'une alerte")
    public NotificationAlert updateStatus(@PathVariable Long id, @RequestParam NotificationStatus status) {
        return notificationService.updateStatus(id, status);
    }

    @PatchMapping("/resolve-by-reference")
    @Operation(summary = "Resoudre les alertes rattachees a un lit")
    public Map<String, Object> resolveByReference(@RequestParam(required = false) String bedId,
                                                  @RequestParam(required = false) String type) {
        notificationService.resolveByReference(bedId, type);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("bedId", bedId);
        response.put("type", type == null || type.isBlank() ? "CLEANING" : type.toUpperCase());
        response.put("message", "Alertes referencees resolues");
        return response;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public org.springframework.http.ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException exception) {
        return org.springframework.http.ResponseEntity.status(HttpStatus.BAD_REQUEST)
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
