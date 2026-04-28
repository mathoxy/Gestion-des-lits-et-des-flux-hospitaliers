package com.hospital.patientflow.service;

import com.hospital.patientflow.model.AssignPatientBedRequest;
import com.hospital.patientflow.model.BedAssignmentRequest;
import com.hospital.patientflow.model.CreatePatientFlowRequest;
import com.hospital.patientflow.model.NotificationRequest;
import com.hospital.patientflow.model.PatientFlow;
import com.hospital.patientflow.model.PatientFlowMetrics;
import com.hospital.patientflow.model.PatientStatus;
import com.hospital.patientflow.model.PlanDischargeRequest;
import com.hospital.patientflow.model.TransferPatientRequest;
import com.hospital.patientflow.repository.PatientFlowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class PatientFlowService {

    private final PatientFlowRepository patientFlowRepository;
    private final BedManagementClient bedManagementClient;
    private final NotificationOpsClient notificationOpsClient;

    public PatientFlowService(PatientFlowRepository patientFlowRepository,
                              BedManagementClient bedManagementClient,
                              NotificationOpsClient notificationOpsClient) {
        this.patientFlowRepository = patientFlowRepository;
        this.bedManagementClient = bedManagementClient;
        this.notificationOpsClient = notificationOpsClient;
    }

    public List<PatientFlow> listFlows() {
        return patientFlowRepository.findAllByOrderByPatientIdAsc();
    }

    public PatientFlowMetrics metrics() {
        List<PatientFlow> flows = patientFlowRepository.findAll();
        return new PatientFlowMetrics(
                flows.size(),
                countByStatus(flows, PatientStatus.WAITING_ADMISSION),
                countByStatus(flows, PatientStatus.ADMITTED),
                countByStatus(flows, PatientStatus.IN_TRANSFER),
                countByStatus(flows, PatientStatus.DISCHARGE_PLANNED),
                countByStatus(flows, PatientStatus.DISCHARGED),
                flows.stream().filter(flow -> flow.getAssignedBedId() == null || flow.getAssignedBedId().isBlank()).count(),
                flows.stream()
                        .filter(flow -> flow.getStatus() == PatientStatus.DISCHARGE_PLANNED)
                        .filter(flow -> flow.getExpectedDischargeDate() != null)
                        .filter(flow -> !flow.getExpectedDischargeDate().isAfter(LocalDate.now()))
                        .count()
        );
    }

    @Transactional
    public PatientFlow createAdmission(CreatePatientFlowRequest request) {
        if (patientFlowRepository.existsById(request.patientId())) {
            throw new IllegalStateException("Un patient avec cet identifiant existe deja");
        }
        PatientFlow flow = new PatientFlow(
                request.patientId(),
                request.hospitalNumber(),
                request.fullName(),
                request.priority(),
                request.origin(),
                request.currentWard(),
                PatientStatus.WAITING_ADMISSION,
                request.expectedDischargeDate(),
                null
        );
        return patientFlowRepository.save(flow);
    }

    @Transactional
    public PatientFlow assignBed(String patientId, AssignPatientBedRequest request) {
        PatientFlow flow = getFlow(patientId);
        assertPatientCanReceiveBed(flow);
        String targetWard = valueOrDefault(request.wardCode(), flow.getCurrentWard());

        bedManagementClient.assignBed(request.bedId(), new BedAssignmentRequest(flow.getPatientId(), targetWard, request.bedType()));
        bedManagementClient.occupyBed(request.bedId());

        if (flow.getAssignedBedId() != null && !flow.getAssignedBedId().isBlank() && !flow.getAssignedBedId().equals(request.bedId())) {
            bedManagementClient.releaseBed(flow.getAssignedBedId());
        }

        flow.setAssignedBedId(request.bedId());
        flow.setCurrentWard(targetWard);
        flow.setStatus(PatientStatus.ADMITTED);
        PatientFlow savedFlow = patientFlowRepository.save(flow);

        notificationOpsClient.createNotification(new NotificationRequest(
                "COORDINATION",
                "MEDIUM",
                request.bedId(),
                savedFlow.getPatientId(),
                "Affectation finalisee pour " + savedFlow.getFullName() + " vers le service " + savedFlow.getCurrentWard()
        ));
        return savedFlow;
    }

    @Transactional
    public PatientFlow transferPatient(String patientId, TransferPatientRequest request) {
        PatientFlow flow = getFlow(patientId);
        if (request.targetWard() == null || request.targetWard().isBlank()) {
            throw new IllegalStateException("Le service cible est obligatoire pour effectuer un transfert");
        }
        if (flow.getStatus() == PatientStatus.DISCHARGED) {
            throw new IllegalStateException("Un patient sorti ne peut plus etre transfere");
        }
        String previousBedId = flow.getAssignedBedId();

        if (request.targetBedId() != null && !request.targetBedId().isBlank()) {
            bedManagementClient.assignBed(request.targetBedId(), new BedAssignmentRequest(flow.getPatientId(), request.targetWard(), request.bedType()));
            bedManagementClient.occupyBed(request.targetBedId());
            flow.setAssignedBedId(request.targetBedId());
            flow.setStatus(PatientStatus.ADMITTED);
            if (previousBedId != null && !previousBedId.isBlank() && !Objects.equals(previousBedId, request.targetBedId())) {
                bedManagementClient.releaseBed(previousBedId);
            }
        } else {
            flow.setAssignedBedId(null);
            flow.setStatus(PatientStatus.IN_TRANSFER);
            if (previousBedId != null && !previousBedId.isBlank()) {
                bedManagementClient.releaseBed(previousBedId);
            }
        }

        flow.setCurrentWard(request.targetWard());
        PatientFlow savedFlow = patientFlowRepository.save(flow);
        notificationOpsClient.createNotification(new NotificationRequest(
                "TRANSPORT",
                "HIGH",
                savedFlow.getAssignedBedId(),
                savedFlow.getPatientId(),
                "Transfert de " + savedFlow.getFullName() + " vers " + savedFlow.getCurrentWard()
        ));
        return savedFlow;
    }

    @Transactional
    public PatientFlow planDischarge(String patientId, PlanDischargeRequest request) {
        PatientFlow flow = getFlow(patientId);
        LocalDate plannedDate = request.plannedDate() == null ? LocalDate.now().plusDays(1) : request.plannedDate();
        if (flow.getStatus() == PatientStatus.DISCHARGED) {
            throw new IllegalStateException("La sortie est deja finalisee pour ce patient");
        }
        flow.setStatus(PatientStatus.DISCHARGE_PLANNED);
        flow.setExpectedDischargeDate(plannedDate);
        PatientFlow savedFlow = patientFlowRepository.save(flow);
        notificationOpsClient.createNotification(new NotificationRequest(
                "DISCHARGE",
                "MEDIUM",
                savedFlow.getAssignedBedId(),
                savedFlow.getPatientId(),
                "Sortie planifiee pour " + savedFlow.getFullName() + " le " + plannedDate
        ));
        return savedFlow;
    }

    @Transactional
    public PatientFlow completeDischarge(String patientId) {
        PatientFlow flow = getFlow(patientId);
        if (flow.getStatus() == PatientStatus.DISCHARGED) {
            throw new IllegalStateException("La sortie est deja finalisee pour ce patient");
        }
        if (flow.getAssignedBedId() != null && !flow.getAssignedBedId().isBlank()) {
            bedManagementClient.releaseBed(flow.getAssignedBedId());
        }
        flow.setAssignedBedId(null);
        flow.setStatus(PatientStatus.DISCHARGED);
        if (flow.getExpectedDischargeDate() == null) {
            flow.setExpectedDischargeDate(LocalDate.now());
        }
        PatientFlow savedFlow = patientFlowRepository.save(flow);
        notificationOpsClient.createNotification(new NotificationRequest(
                "COORDINATION",
                "LOW",
                null,
                savedFlow.getPatientId(),
                "Sortie finalisee pour " + savedFlow.getFullName()
        ));
        return savedFlow;
    }

    private PatientFlow getFlow(String patientId) {
        return patientFlowRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient introuvable: " + patientId));
    }

    private void assertPatientCanReceiveBed(PatientFlow flow) {
        if (flow.getStatus() == PatientStatus.DISCHARGED) {
            throw new IllegalStateException("Un patient sorti ne peut plus recevoir de lit");
        }
    }

    private long countByStatus(List<PatientFlow> flows, PatientStatus status) {
        return flows.stream()
                .filter(flow -> flow.getStatus() == status)
                .count();
    }

    private String valueOrDefault(String candidate, String fallback) {
        return candidate == null || candidate.isBlank() ? fallback : candidate;
    }
}
