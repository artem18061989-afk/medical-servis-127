package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.Patient;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PatientService {
    Optional<Patient> findPatientById(Long patientId);
    List<Patient> findAllByUserIdWithOrganizationAndpatients(UUID userId);
    Patient getByPatientIdWithOrgAndAppeals(Long patientId, Long appealId);
    Optional<Patient> findByUserId(UUID userId);
    Optional<Patient> findPatientByPersonId(Long personId);
    Patient findOnlyPatientById(Long patientId);
}

