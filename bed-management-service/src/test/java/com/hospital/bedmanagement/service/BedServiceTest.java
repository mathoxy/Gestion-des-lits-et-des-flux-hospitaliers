package com.hospital.bedmanagement.service;

import com.hospital.bedmanagement.model.AssignBedRequest;
import com.hospital.bedmanagement.model.Bed;
import com.hospital.bedmanagement.model.BedMetrics;
import com.hospital.bedmanagement.model.BedStatus;
import com.hospital.bedmanagement.repository.BedRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BedServiceTest {

    @Mock
    private BedRepository bedRepository;

    @Mock
    private NotificationOpsClient notificationOpsClient;

    @InjectMocks
    private BedService bedService;

    @Test
    void assignBedShouldReserveFreeBedAndNotify() {
        Bed bed = new Bed("BED-001", "BED-001", "101", "URG", "STANDARD", BedStatus.FREE, null, LocalDateTime.now());
        when(bedRepository.findById("BED-001")).thenReturn(Optional.of(bed));
        when(bedRepository.save(any(Bed.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Bed updatedBed = bedService.assignBed("BED-001", new AssignBedRequest("PAT-101", "URG", "STANDARD"));

        assertThat(updatedBed.getStatus()).isEqualTo(BedStatus.RESERVED);
        assertThat(updatedBed.getCurrentPatientId()).isEqualTo("PAT-101");
        verify(notificationOpsClient).createNotification(any());
    }

    @Test
    void occupyBedShouldRequireReservedStatus() {
        Bed bed = new Bed("BED-002", "BED-002", "102", "URG", "STANDARD", BedStatus.FREE, null, LocalDateTime.now());
        when(bedRepository.findById("BED-002")).thenReturn(Optional.of(bed));

        assertThatThrownBy(() -> bedService.occupyBed("BED-002"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("reserve");
    }

    @Test
    void markAsCleanShouldResolveCleaningAlerts() {
        Bed bed = new Bed("BED-004", "BED-004", "202", "CHIR", "STANDARD", BedStatus.CLEANING, null, LocalDateTime.now());
        when(bedRepository.findById("BED-004")).thenReturn(Optional.of(bed));
        when(bedRepository.save(any(Bed.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Bed updatedBed = bedService.markAsClean("BED-004");

        assertThat(updatedBed.getStatus()).isEqualTo(BedStatus.FREE);
        verify(notificationOpsClient).resolveCleaningAlerts("BED-004");
    }

    @Test
    void metricsShouldAggregateBedStatuses() {
        when(bedRepository.findAll()).thenReturn(List.of(
                new Bed("1", "BED-001", "101", "URG", "STANDARD", BedStatus.FREE, null, LocalDateTime.now()),
                new Bed("2", "BED-002", "102", "URG", "STANDARD", BedStatus.OCCUPIED, "PAT-1", LocalDateTime.now()),
                new Bed("3", "BED-003", "103", "URG", "STANDARD", BedStatus.CLEANING, null, LocalDateTime.now())
        ));

        BedMetrics metrics = bedService.metrics();

        assertThat(metrics.totalBeds()).isEqualTo(3);
        assertThat(metrics.freeBeds()).isEqualTo(1);
        assertThat(metrics.occupiedBeds()).isEqualTo(1);
        assertThat(metrics.cleaningBeds()).isEqualTo(1);
        verify(notificationOpsClient, never()).createNotification(any());
    }
}
