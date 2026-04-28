package com.hospital.notificationops.service;

import com.hospital.notificationops.model.CreateNotificationRequest;
import com.hospital.notificationops.model.NotificationAlert;
import com.hospital.notificationops.model.NotificationMetrics;
import com.hospital.notificationops.model.NotificationPriority;
import com.hospital.notificationops.model.NotificationStatus;
import com.hospital.notificationops.repository.NotificationAlertRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationAlertRepository repository;

    public NotificationService(NotificationAlertRepository repository) {
        this.repository = repository;
    }

    public List<NotificationAlert> listNotifications(String status) {
        if (status == null || status.isBlank()) {
            return repository.findAllByOrderByCreatedAtDesc();
        }
        return repository.findByStatusOrderByCreatedAtDesc(NotificationStatus.valueOf(status.toUpperCase()));
    }

    public NotificationMetrics metrics() {
        List<NotificationAlert> alerts = repository.findAll();
        return new NotificationMetrics(
                alerts.size(),
                countByStatus(alerts, NotificationStatus.OPEN),
                countByStatus(alerts, NotificationStatus.IN_PROGRESS),
                countByStatus(alerts, NotificationStatus.RESOLVED),
                alerts.stream().filter(alert -> alert.getStatus() == NotificationStatus.OPEN)
                        .filter(alert -> alert.getPriority() == NotificationPriority.HIGH)
                        .count(),
                alerts.stream().filter(alert -> alert.getStatus() == NotificationStatus.OPEN)
                        .filter(alert -> "CLEANING".equalsIgnoreCase(alert.getType()))
                        .count()
        );
    }

    @Transactional
    public NotificationAlert createNotification(CreateNotificationRequest request) {
        NotificationPriority priority = request.priority() == null || request.priority().isBlank()
                ? NotificationPriority.MEDIUM
                : NotificationPriority.valueOf(request.priority().toUpperCase());
        NotificationAlert alert = new NotificationAlert(
                request.type().toUpperCase(),
                priority,
                NotificationStatus.OPEN,
                request.bedId(),
                request.patientId(),
                request.message()
        );
        return repository.save(alert);
    }

    @Transactional
    public NotificationAlert updateStatus(Long id, NotificationStatus status) {
        NotificationAlert alert = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Alerte introuvable: " + id));
        alert.setStatus(status);
        return repository.save(alert);
    }

    @Transactional
    public void resolveByReference(String bedId, String type) {
        if (bedId == null || bedId.isBlank()) {
            return;
        }
        String resolvedType = type == null || type.isBlank() ? "CLEANING" : type;
        List<NotificationAlert> alerts = repository.findByBedIdAndTypeIgnoreCaseAndStatusNot(
                bedId,
                resolvedType,
                NotificationStatus.RESOLVED
        );
        alerts.forEach(alert -> alert.setStatus(NotificationStatus.RESOLVED));
        repository.saveAll(alerts);
    }

    private long countByStatus(List<NotificationAlert> alerts, NotificationStatus status) {
        return alerts.stream()
                .filter(alert -> alert.getStatus() == status)
                .count();
    }
}
