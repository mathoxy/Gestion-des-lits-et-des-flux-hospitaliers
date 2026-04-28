package com.hospital.patientflow.service;

import com.hospital.patientflow.model.AssignPatientBedRequest;
import com.hospital.patientflow.model.CreatePatientFlowRequest;
import com.hospital.patientflow.model.PatientFlow;
import com.hospital.patientflow.model.PatientPriority;
import com.hospital.patientflow.model.PatientStatus;
import com.hospital.patientflow.model.PlanDischargeRequest;
import com.hospital.patientflow.model.TransferPatientRequest;
import com.hospital.patientflow.repository.PatientFlowRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientFlowServiceTest {

    @Mock
    private PatientFlowRepository patientFlowRepository;

    @Mock
    private BedManagementClient bedManagementClient;

    @Mock
    private NotificationOpsClient notificationOpsClient;

    @InjectMocks
    private PatientFlowService patientFlowService;

    @Test
    void createAdmissionShouldPersistWaitingPatient() {
        when(patientFlowRepository.existsById("PAT-555")).thenReturn(false);
        when(patientFlowRepository.save(any(PatientFlow.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PatientFlow flow = patientFlowService.createAdmission(new CreatePatientFlowRequest(
                "PAT-555",
                "HN-555",
                "New Patient",
                PatientPriority.HIGH,
                "EMERGENCY",
                "URG",
                LocalDate.now().plusDays(2)
        ));

        assertThat(flow.getStatus()).isEqualTo(PatientStatus.WAITING_ADMISSION);
        assertThat(flow.getAssignedBedId()).isNull();
    }

    @Test
    void assignBedShouldReserveOccupyAndPersistBedReference() {
        PatientFlow flow = new PatientFlow("PAT-101", "HN-1001", "Amine", PatientPriority.HIGH, "EMERGENCY", "URG", PatientStatus.WAITING_ADMISSION, null, null);
        when(patientFlowRepository.findById("PAT-101")).thenReturn(Optional.of(flow));
        when(patientFlowRepository.save(any(PatientFlow.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PatientFlow updatedFlow = patientFlowService.assignBed("PAT-101", new AssignPatientBedRequest("BED-001", "URG", "STANDARD"));

        assertThat(updatedFlow.getAssignedBedId()).isEqualTo("BED-001");
        assertThat(updatedFlow.getStatus()).isEqualTo(PatientStatus.ADMITTED);
        verify(bedManagementClient).assignBed(any(), any());
        verify(bedManagementClient).occupyBed("BED-001");
        verify(notificationOpsClient).createNotification(any());
    }

    @Test
    void transferPatientWithTargetBedShouldReleasePreviousBed() {
        PatientFlow flow = new PatientFlow("PAT-202", "HN-1002", "Salma", PatientPriority.MEDIUM, "EMERGENCY", "URG", PatientStatus.ADMITTED, null, "BED-OLD");
        when(patientFlowRepository.findById("PAT-202")).thenReturn(Optional.of(flow));
        when(patientFlowRepository.save(any(PatientFlow.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PatientFlow updatedFlow = patientFlowService.transferPatient("PAT-202", new TransferPatientRequest("CHIR", "BED-NEW", "ICU"));

        assertThat(updatedFlow.getCurrentWard()).isEqualTo("CHIR");
        assertThat(updatedFlow.getAssignedBedId()).isEqualTo("BED-NEW");
        verify(bedManagementClient).releaseBed("BED-OLD");
    }

    @Test
    void completeDischargeShouldReleaseAssignedBed() {
        PatientFlow flow = new PatientFlow("PAT-303", "HN-1003", "Youssef", PatientPriority.CRITICAL, "ICU", "CHIR", PatientStatus.DISCHARGE_PLANNED, LocalDate.now(), "BED-003");
        when(patientFlowRepository.findById("PAT-303")).thenReturn(Optional.of(flow));
        when(patientFlowRepository.save(any(PatientFlow.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PatientFlow updatedFlow = patientFlowService.completeDischarge("PAT-303");

        assertThat(updatedFlow.getStatus()).isEqualTo(PatientStatus.DISCHARGED);
        assertThat(updatedFlow.getAssignedBedId()).isNull();
        verify(bedManagementClient).releaseBed("BED-003");
    }

    @Test
    void planDischargeShouldNotifyOperations() {
        PatientFlow flow = new PatientFlow("PAT-404", "HN-1004", "Sara", PatientPriority.LOW, "WARD", "CARD", PatientStatus.ADMITTED, null, "BED-005");
        when(patientFlowRepository.findById("PAT-404")).thenReturn(Optional.of(flow));
        when(patientFlowRepository.save(any(PatientFlow.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PatientFlow updatedFlow = patientFlowService.planDischarge("PAT-404", new PlanDischargeRequest(LocalDate.now().plusDays(1)));

        assertThat(updatedFlow.getStatus()).isEqualTo(PatientStatus.DISCHARGE_PLANNED);
        verify(notificationOpsClient).createNotification(any());
        verify(bedManagementClient, never()).releaseBed(any());
    }
}
