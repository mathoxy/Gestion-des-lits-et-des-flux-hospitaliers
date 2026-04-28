package com.hospital.dashboard.service;

import com.hospital.dashboard.model.BedMetrics;
import com.hospital.dashboard.model.CapacityForecast;
import com.hospital.dashboard.model.DashboardSummary;
import com.hospital.dashboard.model.NotificationMetrics;
import com.hospital.dashboard.model.PatientFlowMetrics;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private BedManagementMetricsClient bedManagementMetricsClient;

    @Mock
    private PatientFlowMetricsClient patientFlowMetricsClient;

    @Mock
    private NotificationMetricsClient notificationMetricsClient;

    @Mock
    private CapacityPredictionClient capacityPredictionClient;

    @Mock
    private OperationsGatewayService operationsGatewayService;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void summaryShouldAggregateLiveMetrics() {
        when(bedManagementMetricsClient.metrics()).thenReturn(new BedMetrics(10, 3, 1, 5, 1, 0));
        when(patientFlowMetricsClient.metrics()).thenReturn(new PatientFlowMetrics(8, 2, 5, 1, 1, 0, 2, 1));
        when(notificationMetricsClient.metrics()).thenReturn(new NotificationMetrics(6, 4, 1, 1, 2, 1));
        when(capacityPredictionClient.forecast(10, 6, 2, 1))
                .thenReturn(new CapacityForecast(10, 7, 3, 70.0, "MEDIUM", "Surveiller"));

        DashboardSummary summary = dashboardService.summary();

        assertThat(summary.totalBeds()).isEqualTo(10);
        assertThat(summary.openOperationalAlerts()).isEqualTo(4);
        assertThat(summary.globalOccupancyRate()).isEqualTo(60.0);
        assertThat(summary.predictedOccupancyRate()).isEqualTo(70.0);
    }
}
