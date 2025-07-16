package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentPatientInfoResp;
import academy.kata.mis.medicalservice.model.entity.Patient;


public interface PatientBusinessService {
    GetCurrentPatientInfoResp getCurrentPatientInfo(Patient patient);

    Patient getPatientByPersonIdAndAppealId(Long patientId, Long appealId);
}
