package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentPatientInfoResp;
import academy.kata.mis.medicalservice.model.entity.Patient;

import java.util.UUID;

public interface PatientBusinessService {
    GetCurrentPatientInfoResp getCurrentPatientInfo(Patient patient);
    Patient checkPatientAccess(Long patientId, UUID authenticatedUserId);
}
