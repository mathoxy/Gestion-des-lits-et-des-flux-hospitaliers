package com.hospital.dashboard.model;

public record BedMetrics(
        long totalBeds,
        long freeBeds,
        long reservedBeds,
        long occupiedBeds,
        long cleaningBeds,
        long maintenanceBeds
) {
}
