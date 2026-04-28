package com.hospital.patientflow.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreatePatientFlowRequest(
        @NotBlank(message = "patientId is required")
        String patientId,
        @NotBlank(message = "hospitalNumber is required")
        String hospitalNumber,
        @NotBlank(message = "fullName is required")
        String fullName,
        @NotNull(message = "priority is required")
        PatientPriority priority,
        @NotBlank(message = "origin is required")
        String origin,
        @NotBlank(message = "currentWard is required")
        String currentWard,
        LocalDate expectedDischargeDate
) {
}
