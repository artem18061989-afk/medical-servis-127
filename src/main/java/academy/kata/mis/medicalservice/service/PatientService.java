package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.Patient;

public interface PatientService {
    Patient findPatientById(Long patientId);
}
