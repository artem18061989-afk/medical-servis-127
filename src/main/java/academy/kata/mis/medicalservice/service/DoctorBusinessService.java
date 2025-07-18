package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetCurrentDoctorInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetCurrentUserDoctorsResp;

import java.util.UUID;

public interface DoctorBusinessService {
    GetCurrentUserDoctorsResp getCurrentUserDoctors(UUID userId);

    GetCurrentDoctorInfoResp getCurrentDoctorInfo(Long personId);
}