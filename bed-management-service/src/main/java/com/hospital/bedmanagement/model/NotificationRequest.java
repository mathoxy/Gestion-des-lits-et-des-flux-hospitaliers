package com.hospital.bedmanagement.model;

public record NotificationRequest(
        String type,
        String priority,
        String bedId,
        String patientId,
        String message
) {
}
