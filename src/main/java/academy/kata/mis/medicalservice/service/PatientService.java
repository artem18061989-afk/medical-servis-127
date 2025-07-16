package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.Patient;

import java.util.Optional;

public interface PatientService {
    Optional<Patient> findPatientById(Long patientId);

    Patient getPatientByPersonId(Long patientId, Long appealId);
}

