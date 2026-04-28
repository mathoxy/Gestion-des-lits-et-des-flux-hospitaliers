package com.hospital.notificationops.service;

import com.hospital.notificationops.model.CreateNotificationRequest;
import com.hospital.notificationops.model.NotificationAlert;
import com.hospital.notificationops.model.NotificationMetrics;
import com.hospital.notificationops.model.NotificationPriority;
import com.hospital.notificationops.model.NotificationStatus;
import com.hospital.notificationops.repository.NotificationAlertRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationAlertRepository repository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void createNotificationShouldDefaultPriorityToMedium() {
        when(repository.save(any(NotificationAlert.class))).thenAnswer(invocation -> invocation.getArgument(0));

        NotificationAlert alert = notificationService.createNotification(new CreateNotificationRequest(
                "cleaning",
                null,
                "BED-004",
                null,
                "Nettoyage requis"
        ));

        assertThat(alert.getPriority()).isEqualTo(NotificationPriority.MEDIUM);
        assertThat(alert.getStatus()).isEqualTo(NotificationStatus.OPEN);
        assertThat(alert.getType()).isEqualTo("CLEANING");
    }

    @Test
    void updateStatusShouldPersistResolution() {
        NotificationAlert alert = new NotificationAlert("TRANSPORT", NotificationPriority.HIGH, NotificationStatus.OPEN, "BED-002", "PAT-202", "Transport");
        when(repository.findById(1L)).thenReturn(Optional.of(alert));
        when(repository.save(any(NotificationAlert.class))).thenAnswer(invocation -> invocation.getArgument(0));

        NotificationAlert updatedAlert = notificationService.updateStatus(1L, NotificationStatus.RESOLVED);

        assertThat(updatedAlert.getStatus()).isEqualTo(NotificationStatus.RESOLVED);
    }

    @Test
    void metricsShouldCountOpenAndHighPriorityAlerts() {
        when(repository.findAll()).thenReturn(List.of(
                new NotificationAlert("CLEANING", NotificationPriority.HIGH, NotificationStatus.OPEN, "BED-004", null, "Cleaning"),
                new NotificationAlert("TRANSPORT", NotificationPriority.MEDIUM, NotificationStatus.IN_PROGRESS, null, "PAT-202", "Transport"),
                new NotificationAlert("COORDINATION", NotificationPriority.LOW, NotificationStatus.RESOLVED, null, "PAT-101", "Coordination")
        ));

        NotificationMetrics metrics = notificationService.metrics();

        assertThat(metrics.totalAlerts()).isEqualTo(3);
        assertThat(metrics.openAlerts()).isEqualTo(1);
        assertThat(metrics.highPriorityOpenAlerts()).isEqualTo(1);
        assertThat(metrics.cleaningAlertsOpen()).isEqualTo(1);
    }

    @Test
    void resolveByReferenceShouldResolveOpenAlertsForBed() {
        NotificationAlert alert = new NotificationAlert("CLEANING", NotificationPriority.HIGH, NotificationStatus.OPEN, "BED-004", null, "Cleaning");
        when(repository.findByBedIdAndTypeIgnoreCaseAndStatusNot("BED-004", "CLEANING", NotificationStatus.RESOLVED))
                .thenReturn(List.of(alert));

        notificationService.resolveByReference("BED-004", "CLEANING");

        assertThat(alert.getStatus()).isEqualTo(NotificationStatus.RESOLVED);
        verify(repository).saveAll(List.of(alert));
    }
}
