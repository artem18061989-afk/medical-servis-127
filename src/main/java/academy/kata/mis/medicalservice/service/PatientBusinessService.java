package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentUserPatientsResp;

import java.util.UUID;

public interface PatientBusinessService {
    GetCurrentUserPatientsResp getCurrentUserPatient(UUID userId);
}
