package com.hospital.bedmanagement.model;

import jakarta.validation.constraints.NotBlank;

public record AssignBedRequest(
        @NotBlank(message = "patientId is required")
        String patientId,
        String wardCode,
        String bedType
) {
}
