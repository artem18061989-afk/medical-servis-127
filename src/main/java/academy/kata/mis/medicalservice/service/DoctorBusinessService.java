package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetCurrentUserDoctorsResp;
import academy.kata.mis.medicalservice.model.entity.Doctor;

import java.util.UUID;

public interface DoctorBusinessService {
    GetCurrentUserDoctorsResp getCurrentUserDoctors(UUID userId);

    Doctor getDoctorByEmployeeId(Long doctorId);
}