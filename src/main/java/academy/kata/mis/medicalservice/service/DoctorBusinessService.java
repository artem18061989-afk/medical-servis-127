package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.doctor.*;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.model.enums.ordering.TalonOrder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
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
    GetDoctorTalonsByParamResp getDoctorTalonsByParamResp(Doctor doctor,
                                                          int size, int page,
                                                          LocalDateTime dateStart,
                                                          LocalDateTime dateEnd,
                                                          TalonOrder daysOrder,
                                                          TalonOrder talonsOrder) throws Exception;

    List<DoctorIdentityDto> getDoctorIdentitiesByDepartment(Long departmentId);
}