package com.hospital.dashboard.model;

public record CapacityForecast(
        int totalBeds,
        int predictedOccupiedBeds,
        int remainingBeds,
        double predictedOccupancyRate,
        String riskLevel,
        String recommendation
) {
}
