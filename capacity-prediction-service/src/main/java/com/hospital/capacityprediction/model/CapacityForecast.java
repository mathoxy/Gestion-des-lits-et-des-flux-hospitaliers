package com.hospital.capacityprediction.model;

public record CapacityForecast(
        int totalBeds,
        int predictedOccupiedBeds,
        int remainingBeds,
        double predictedOccupancyRate,
        String riskLevel,
        String recommendation
) {
}
