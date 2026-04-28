package com.hospital.dashboard.model;

import java.util.List;
import java.util.Map;

public record DashboardOverview(
        DashboardSummary summary,
        BedMetrics bedMetrics,
        PatientFlowMetrics patientMetrics,
        NotificationMetrics notificationMetrics,
        CapacityForecast capacityForecast,
        List<Map<String, Object>> beds,
        List<Map<String, Object>> patients,
        List<Map<String, Object>> notifications
) {
}
