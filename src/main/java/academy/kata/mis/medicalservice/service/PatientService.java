package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentPatientInfoResp;
import academy.kata.mis.medicalservice.model.entity.Patient;

import java.util.UUID;


public interface PatientService {
    GetCurrentPatientInfoResp getCurrentPatientInfo(Patient patient);

    Patient findPatientById(Long patientId);

    Patient findPatientByUserId(UUID authenticatedUserId);
}
