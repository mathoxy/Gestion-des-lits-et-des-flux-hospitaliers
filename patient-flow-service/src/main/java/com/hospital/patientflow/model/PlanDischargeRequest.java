package com.hospital.patientflow.model;

import jakarta.validation.constraints.FutureOrPresent;

import java.time.LocalDate;

public record PlanDischargeRequest(
        @FutureOrPresent(message = "plannedDate must not be in the past")
        LocalDate plannedDate
) {
}
