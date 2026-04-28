package com.hospital.bedmanagement.service;

import com.hospital.bedmanagement.model.AssignBedRequest;
import com.hospital.bedmanagement.model.Bed;
import com.hospital.bedmanagement.model.BedMetrics;
import com.hospital.bedmanagement.model.BedStatus;
import com.hospital.bedmanagement.model.NotificationRequest;
import com.hospital.bedmanagement.repository.BedRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BedService {

    private final BedRepository bedRepository;
    private final NotificationOpsClient notificationOpsClient;

    public BedService(BedRepository bedRepository, NotificationOpsClient notificationOpsClient) {
        this.bedRepository = bedRepository;
        this.notificationOpsClient = notificationOpsClient;
    }

    public List<Bed> listBeds() {
        return bedRepository.findAllByOrderByCodeAsc();
    }

    public List<Bed> availableBeds(String wardCode) {
        if (wardCode == null || wardCode.isBlank()) {
            return bedRepository.findByStatusOrderByCodeAsc(BedStatus.FREE);
        }
        return bedRepository.findByWardCodeIgnoreCaseAndStatusOrderByCodeAsc(wardCode, BedStatus.FREE);
    }

    public BedMetrics metrics() {
        List<Bed> beds = bedRepository.findAll();
        return new BedMetrics(
                beds.size(),
                countByStatus(beds, BedStatus.FREE),
                countByStatus(beds, BedStatus.RESERVED),
                countByStatus(beds, BedStatus.OCCUPIED),
                countByStatus(beds, BedStatus.CLEANING),
                countByStatus(beds, BedStatus.MAINTENANCE)
        );
    }

    @Transactional
    public Bed assignBed(String bedId, AssignBedRequest request) {
        Bed bed = getBed(bedId);
        if (bed.getStatus() != BedStatus.FREE) {
            throw new IllegalStateException("Conflit d'affectation: le lit " + bed.getCode() + " n'est pas disponible");
        }
        if (request.patientId() == null || request.patientId().isBlank()) {
            throw new IllegalStateException("L'identifiant patient est obligatoire pour reserver un lit");
        }
        if (request.wardCode() != null && !request.wardCode().isBlank() && !bed.getWardCode().equalsIgnoreCase(request.wardCode())) {
            throw new IllegalStateException("Conflit d'affectation: le lit ne correspond pas au service demande");
        }
        if (request.bedType() != null && !request.bedType().isBlank() && !bed.getType().equalsIgnoreCase(request.bedType())) {
            throw new IllegalStateException("Conflit d'affectation: le type de lit ne correspond pas au besoin");
        }
        bed.setStatus(BedStatus.RESERVED);
        bed.setCurrentPatientId(request.patientId());
        Bed savedBed = bedRepository.save(bed);
        notificationOpsClient.createNotification(new NotificationRequest(
                "TRANSPORT",
                "MEDIUM",
                savedBed.getId(),
                savedBed.getCurrentPatientId(),
                "Preparation du lit et coordination du transport pour " + savedBed.getCode()
        ));
        return savedBed;
    }

    @Transactional
    public Bed occupyBed(String bedId) {
        Bed bed = getBed(bedId);
        if (bed.getStatus() != BedStatus.RESERVED) {
            throw new IllegalStateException("Le lit doit etre reserve avant de passer en occupe");
        }
        bed.setStatus(BedStatus.OCCUPIED);
        return bedRepository.save(bed);
    }

    @Transactional
    public Bed releaseBed(String bedId) {
        Bed bed = getBed(bedId);
        if (bed.getStatus() != BedStatus.RESERVED && bed.getStatus() != BedStatus.OCCUPIED) {
            throw new IllegalStateException("Le lit ne peut etre libere que s'il est reserve ou occupe");
        }
        bed.setStatus(BedStatus.CLEANING);
        bed.setCurrentPatientId(null);
        Bed savedBed = bedRepository.save(bed);
        notificationOpsClient.createNotification(new NotificationRequest(
                "CLEANING",
                "HIGH",
                savedBed.getId(),
                null,
                "Nettoyage requis pour remettre " + savedBed.getCode() + " en service"
        ));
        return savedBed;
    }

    @Transactional
    public Bed markAsClean(String bedId) {
        Bed bed = getBed(bedId);
        if (bed.getStatus() != BedStatus.CLEANING && bed.getStatus() != BedStatus.MAINTENANCE) {
            throw new IllegalStateException("Le lit doit etre en nettoyage ou maintenance avant remise en service");
        }
        bed.setStatus(BedStatus.FREE);
        bed.setCurrentPatientId(null);
        Bed savedBed = bedRepository.save(bed);
        notificationOpsClient.resolveCleaningAlerts(savedBed.getId());
        return savedBed;
    }

    private Bed getBed(String bedId) {
        return bedRepository.findById(bedId)
                .orElseThrow(() -> new IllegalArgumentException("Lit introuvable: " + bedId));
    }

    private long countByStatus(List<Bed> beds, BedStatus status) {
        return beds.stream()
                .filter(bed -> bed.getStatus() == status)
                .count();
    }
}
