package com.hospital.patientflow.repository;

import com.hospital.patientflow.model.PatientFlow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PatientFlowRepository extends JpaRepository<PatientFlow, String> {

    List<PatientFlow> findAllByOrderByPatientIdAsc();
}
