package com.hospital.dashboard.model;

public record NotificationMetrics(
        long totalAlerts,
        long openAlerts,
        long inProgressAlerts,
        long resolvedAlerts,
        long highPriorityOpenAlerts,
        long cleaningAlertsOpen
) {
}
