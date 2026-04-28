package com.hospital.bedmanagement.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "beds", schema = "bed_management")
public class Bed {

    @Id
    @Column(name = "id", nullable = false, length = 50)
    private String id;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "room_number", nullable = false, length = 20)
    private String roomNumber;

    @Column(name = "ward_code", nullable = false, length = 20)
    private String wardCode;

    @Column(name = "type", nullable = false, length = 30)
    private String type;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BedStatus status;

    @Column(name = "current_patient_id", length = 50)
    private String currentPatientId;

    @Column(name = "last_updated", nullable = false)
    private LocalDateTime lastUpdated;

    public Bed() {
    }

    public Bed(String id, String code, String roomNumber, String wardCode, String type, BedStatus status, String currentPatientId, LocalDateTime lastUpdated) {
        this.id = id;
        this.code = code;
        this.roomNumber = roomNumber;
        this.wardCode = wardCode;
        this.type = type;
        this.status = status;
        this.currentPatientId = currentPatientId;
        this.lastUpdated = lastUpdated;
    }

    @PrePersist
    @PreUpdate
    public void touch() {
        this.lastUpdated = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getWardCode() {
        return wardCode;
    }

    public String getType() {
        return type;
    }

    public BedStatus getStatus() {
        return status;
    }

    public String getCurrentPatientId() {
        return currentPatientId;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setStatus(BedStatus status) {
        this.status = status;
    }

    public void setCurrentPatientId(String currentPatientId) {
        this.currentPatientId = currentPatientId;
    }
}
