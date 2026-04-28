package com.hospital.patientflow.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "patient_flows", schema = "patient_flow")
public class PatientFlow {

    @Id
    @Column(name = "patient_id", nullable = false, length = 50)
    private String patientId;

    @Column(name = "hospital_number", nullable = false, unique = true, length = 50)
    private String hospitalNumber;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    private PatientPriority priority;

    @Column(name = "origin", nullable = false, length = 40)
    private String origin;

    @Column(name = "current_ward", nullable = false, length = 20)
    private String currentWard;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private PatientStatus status;

    @Column(name = "expected_discharge_date")
    private LocalDate expectedDischargeDate;

    @Column(name = "assigned_bed_id", length = 50)
    private String assignedBedId;

    public PatientFlow() {
    }

    public PatientFlow(String patientId, String hospitalNumber, String fullName, PatientPriority priority, String origin, String currentWard, PatientStatus status, LocalDate expectedDischargeDate, String assignedBedId) {
        this.patientId = patientId;
        this.hospitalNumber = hospitalNumber;
        this.fullName = fullName;
        this.priority = priority;
        this.origin = origin;
        this.currentWard = currentWard;
        this.status = status;
        this.expectedDischargeDate = expectedDischargeDate;
        this.assignedBedId = assignedBedId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getHospitalNumber() {
        return hospitalNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public PatientPriority getPriority() {
        return priority;
    }

    public String getOrigin() {
        return origin;
    }

    public String getCurrentWard() {
        return currentWard;
    }

    public PatientStatus getStatus() {
        return status;
    }

    public LocalDate getExpectedDischargeDate() {
        return expectedDischargeDate;
    }

    public String getAssignedBedId() {
        return assignedBedId;
    }

    public void setCurrentWard(String currentWard) {
        this.currentWard = currentWard;
    }

    public void setStatus(PatientStatus status) {
        this.status = status;
    }

    public void setExpectedDischargeDate(LocalDate expectedDischargeDate) {
        this.expectedDischargeDate = expectedDischargeDate;
    }

    public void setAssignedBedId(String assignedBedId) {
        this.assignedBedId = assignedBedId;
    }
}
