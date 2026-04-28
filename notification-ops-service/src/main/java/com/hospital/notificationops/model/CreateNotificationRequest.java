package com.hospital.notificationops.model;

import jakarta.validation.constraints.NotBlank;

public record CreateNotificationRequest(
        @NotBlank(message = "type is required")
        String type,
        String priority,
        String bedId,
        String patientId,
        @NotBlank(message = "message is required")
        String message
) {
}
