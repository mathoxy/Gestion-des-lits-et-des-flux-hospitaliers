package com.hospital.capacityprediction.controller;

import com.hospital.capacityprediction.model.CapacityForecast;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/capacity")
@Tag(name = "Capacity Prediction", description = "Prediction simple d'occupation des lits")
public class CapacityController {

    @GetMapping("/forecast")
    @Operation(summary = "Predire le taux d'occupation")
    public CapacityForecast forecast(@RequestParam(defaultValue = "100") int totalBeds,
                                     @RequestParam(defaultValue = "78") int occupiedBeds,
                                     @RequestParam(defaultValue = "12") int plannedAdmissions,
                                     @RequestParam(defaultValue = "8") int plannedDischarges) {
        if (totalBeds < 0 || occupiedBeds < 0 || plannedAdmissions < 0 || plannedDischarges < 0) {
            throw new IllegalArgumentException("Les parametres de capacite doivent etre positifs");
        }
        if (occupiedBeds > totalBeds) {
            throw new IllegalArgumentException("Le nombre de lits occupes ne peut pas depasser le nombre total de lits");
        }

        int predictedOccupiedBeds = Math.max(0, occupiedBeds + plannedAdmissions - plannedDischarges);
        double occupancyRate = totalBeds == 0 ? 0.0 : (predictedOccupiedBeds * 100.0) / totalBeds;
        int remainingBeds = Math.max(0, totalBeds - predictedOccupiedBeds);

        return new CapacityForecast(
                totalBeds,
                predictedOccupiedBeds,
                remainingBeds,
                Math.max(0.0, occupancyRate),
                occupancyRate > 90 ? "HIGH" : occupancyRate > 75 ? "MEDIUM" : "LOW",
                occupancyRate > 90
                        ? "Declencher un plan de fluidification et accelerer les sorties"
                        : occupancyRate > 75
                        ? "Surveiller les admissions et preparer des lits en anticipation"
                        : "Capacite maitrisee"
        );
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(IllegalArgumentException.class)
    public org.springframework.http.ResponseEntity<java.util.Map<String, Object>> handleIllegalArgument(IllegalArgumentException exception) {
        return org.springframework.http.ResponseEntity.badRequest()
                .body(java.util.Map.of("error", exception.getMessage()));
    }
}
