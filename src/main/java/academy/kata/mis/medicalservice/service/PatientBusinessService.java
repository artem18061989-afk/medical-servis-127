package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentPatientInfoResp;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentUserPatientsResp;

import java.util.UUID;

public interface PatientBusinessService {
    GetCurrentPatientInfoResp getCurrentPatientInfo(Patient patient);

    GetCurrentUserPatientsResp getCurrentUserPatient(UUID userId);

    Patient getPatientByPersonIdAndAppealId(Long patientId, Long appealId);
}
