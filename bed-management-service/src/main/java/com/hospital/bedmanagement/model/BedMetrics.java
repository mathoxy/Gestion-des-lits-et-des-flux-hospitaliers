package com.hospital.bedmanagement.model;

public record BedMetrics(
        long totalBeds,
        long freeBeds,
        long reservedBeds,
        long occupiedBeds,
        long cleaningBeds,
        long maintenanceBeds
) {
}
