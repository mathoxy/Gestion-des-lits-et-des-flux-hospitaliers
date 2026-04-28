package com.hospital.dashboard.model;

import java.util.List;

public record DashboardSummary(
        double globalOccupancyRate,
        long totalBeds,
        long occupiedBeds,
        long freeBeds,
        long waitingPatientsInEmergency,
        long admittedPatients,
        long patientsWithoutBed,
        long plannedDischargesBeforeNoon,
        long bedsInCleaning,
        long openOperationalAlerts,
        long highPriorityOperationalAlerts,
        double predictedOccupancyRate,
        String forecastRiskLevel,
        String forecastRecommendation,
        List<String> kpis
) {
}
