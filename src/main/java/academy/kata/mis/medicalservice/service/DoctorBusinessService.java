package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetCurrentDoctorInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetCurrentUserDoctorsResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorCurrentDayTalonsResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetAppealsByPatientResp;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;

import java.time.LocalDate;
import java.util.UUID;

public interface DoctorBusinessService {
    GetCurrentUserDoctorsResp getCurrentUserDoctors(UUID userId);

    GetCurrentDoctorInfoResp getCurrentDoctorInfo(Long personId);

    GetDoctorCurrentDayTalonsResp getDoctorCurrentDayTalonsResp(Doctor doctor,
                                                                LocalDate now,
                                                                PositionShortDto positionShort);

    GetAppealsByPatientResp getAppealsByPatient(Long patientId,
                                                AppealStatus status,
                                                int page,
                                                int size);
}