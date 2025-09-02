package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorsTalonsResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentPatientInfoResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentUserPatientsResp;
import academy.kata.mis.medicalservice.dto.contract.patient.SignUpForTalonResp;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.model.enums.ordering.DateOrder;
import java.time.LocalDateTime;
import java.util.UUID;

public interface PatientBusinessService {
    GetCurrentPatientInfoResp getCurrentPatientInfo(Patient patient);

    GetCurrentUserPatientsResp getCurrentUserPatient(UUID userId);

    GetDoctorsTalonsResp getDoctorsTalons(Long patientId,
                                          Long doctorId,
                                          LocalDateTime dateStart,
                                          LocalDateTime dateEnd,
                                          int page,
                                          int count,
                                          DateOrder order);

    SignUpForTalonResp getSignUpForTalon(Talon talon, Patient patient, Long patientId);
}
