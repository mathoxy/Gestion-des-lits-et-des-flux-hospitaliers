package com.hospital.patientflow.model;

import jakarta.validation.constraints.NotBlank;

public record AssignPatientBedRequest(
        @NotBlank(message = "bedId is required")
        String bedId,
        String wardCode,
        String bedType
) {
}
