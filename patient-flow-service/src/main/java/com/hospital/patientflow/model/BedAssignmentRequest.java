package com.hospital.patientflow.model;

public record BedAssignmentRequest(
        String patientId,
        String wardCode,
        String bedType
) {
}
