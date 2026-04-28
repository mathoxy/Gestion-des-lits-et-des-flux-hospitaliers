package com.hospital.bedmanagement.repository;

import com.hospital.bedmanagement.model.Bed;
import com.hospital.bedmanagement.model.BedStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BedRepository extends JpaRepository<Bed, String> {

    List<Bed> findAllByOrderByCodeAsc();

    List<Bed> findByStatusOrderByCodeAsc(BedStatus status);

    List<Bed> findByWardCodeIgnoreCaseAndStatusOrderByCodeAsc(String wardCode, BedStatus status);

    Optional<Bed> findByCurrentPatientId(String currentPatientId);
}
