package com.hospital.patientflow.model;

import jakarta.validation.constraints.NotBlank;

public record TransferPatientRequest(
        @NotBlank(message = "targetWard is required")
        String targetWard,
        String targetBedId,
        String bedType
) {
}
