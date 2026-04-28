package com.hospital.patientflow.model;

public record PatientFlowMetrics(
        long totalPatients,
        long waitingAdmission,
        long admitted,
        long inTransfer,
        long dischargePlanned,
        long discharged,
        long patientsWithoutBed,
        long plannedDischargesBeforeNoon
) {
}
