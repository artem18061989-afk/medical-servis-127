package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetAppealInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetEmployeeStatusAndPositionShortDtoResp;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.mapper.DoctorAppealMapper;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.service.AppealBusinessService;
import academy.kata.mis.medicalservice.service.AppealService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppealBusinessServiceImpl implements AppealBusinessService {
    private final DoctorAppealMapper doctorAppealMapper;

    @Override
    public GetAppealInfoResp getAppealInfo(Doctor doctor, Patient patient, Appeal appeal, List<PersonShortDto> personShorts, GetEmployeeStatusAndPositionShortDtoResp statusAndPosition) {
        log.debug("[getGetAppealInfoResp request]");
        return doctorAppealMapper.getGetAppealInfoResp(
                doctor, patient.getPersonId(), appeal, personShorts, statusAndPosition);
    }
}
