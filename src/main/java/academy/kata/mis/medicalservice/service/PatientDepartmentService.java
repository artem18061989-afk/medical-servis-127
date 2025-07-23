package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.patient.GetDepartmentsResp;
import academy.kata.mis.medicalservice.model.entity.Patient;

public interface PatientDepartmentService {
    GetDepartmentsResp getDepartmentsWithFreeTalons(Patient patient);
}
