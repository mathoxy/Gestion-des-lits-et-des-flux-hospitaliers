package com.hospital.dashboard.service;

import com.hospital.dashboard.model.BedMetrics;
import com.hospital.dashboard.model.CapacityForecast;
import com.hospital.dashboard.model.DashboardOverview;
import com.hospital.dashboard.model.DashboardSummary;
import com.hospital.dashboard.model.NotificationMetrics;
import com.hospital.dashboard.model.PatientFlowMetrics;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardService {

    private final BedManagementMetricsClient bedManagementMetricsClient;
    private final PatientFlowMetricsClient patientFlowMetricsClient;
    private final NotificationMetricsClient notificationMetricsClient;
    private final CapacityPredictionClient capacityPredictionClient;
    private final OperationsGatewayService operationsGatewayService;

    public DashboardService(BedManagementMetricsClient bedManagementMetricsClient,
                            PatientFlowMetricsClient patientFlowMetricsClient,
                            NotificationMetricsClient notificationMetricsClient,
                            CapacityPredictionClient capacityPredictionClient,
                            OperationsGatewayService operationsGatewayService) {
        this.bedManagementMetricsClient = bedManagementMetricsClient;
        this.patientFlowMetricsClient = patientFlowMetricsClient;
        this.notificationMetricsClient = notificationMetricsClient;
        this.capacityPredictionClient = capacityPredictionClient;
        this.operationsGatewayService = operationsGatewayService;
    }

    public DashboardSummary summary() {
        BedMetrics bedMetrics = bedManagementMetricsClient.metrics();
        PatientFlowMetrics patientMetrics = patientFlowMetricsClient.metrics();
        NotificationMetrics notificationMetrics = notificationMetricsClient.metrics();
        CapacityForecast forecast = capacityPredictionClient.forecast(
                bedMetrics.totalBeds(),
                bedMetrics.occupiedBeds() + bedMetrics.reservedBeds(),
                patientMetrics.waitingAdmission(),
                patientMetrics.plannedDischargesBeforeNoon()
        );

        double occupancyRate = bedMetrics.totalBeds() == 0
                ? 0.0
                : ((bedMetrics.occupiedBeds() + bedMetrics.reservedBeds()) * 100.0) / bedMetrics.totalBeds();

        return new DashboardSummary(
                occupancyRate,
                bedMetrics.totalBeds(),
                bedMetrics.occupiedBeds(),
                bedMetrics.freeBeds(),
                patientMetrics.waitingAdmission(),
                patientMetrics.admitted(),
                patientMetrics.patientsWithoutBed(),
                patientMetrics.plannedDischargesBeforeNoon(),
                bedMetrics.cleaningBeds(),
                notificationMetrics.openAlerts(),
                notificationMetrics.highPriorityOpenAlerts(),
                forecast.predictedOccupancyRate(),
                forecast.riskLevel(),
                forecast.recommendation(),
                List.of(
                        "Temps moyen d'attente avant attribution d'un lit",
                        "Taux d'occupation par service",
                        "Duree moyenne de nettoyage",
                        "Nombre de transferts inter-services",
                        "Patients admis sans lit attribue",
                        "Backlog d'alertes operationnelles"
                )
        );
    }

    public DashboardOverview overview() {
        BedMetrics bedMetrics = operationsGatewayService.bedMetrics();
        PatientFlowMetrics patientMetrics = operationsGatewayService.patientMetrics();
        NotificationMetrics notificationMetrics = operationsGatewayService.notificationMetrics();
        CapacityForecast capacityForecast = operationsGatewayService.capacityForecast(
                bedMetrics.totalBeds(),
                bedMetrics.occupiedBeds() + bedMetrics.reservedBeds(),
                patientMetrics.waitingAdmission(),
                patientMetrics.plannedDischargesBeforeNoon()
        );

        return new DashboardOverview(
                summary(),
                bedMetrics,
                patientMetrics,
                notificationMetrics,
                capacityForecast,
                operationsGatewayService.beds(),
                operationsGatewayService.patients(),
                operationsGatewayService.notifications()
        );
    }
}
