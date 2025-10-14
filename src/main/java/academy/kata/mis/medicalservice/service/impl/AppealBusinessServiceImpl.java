package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetAppealFullInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetAppealInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetEmployeeStatusAndPositionShortDtoResp;
import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepShortDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitFullDto;
import academy.kata.mis.medicalservice.mapper.*;
import academy.kata.mis.medicalservice.model.entity.*;
import academy.kata.mis.medicalservice.service.AppealBusinessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppealBusinessServiceImpl implements AppealBusinessService {
    private final DoctorAppealMapper doctorAppealMapper;
    private final DiseaseDepMapper diseaseDepMapper;
    private final PatientMapper patientMapper;
    private final DoctorMapper doctorMapper;
    private final VisitMapper visitMapper;

    @Override
    public GetAppealInfoResp getAppealInfo(Doctor doctor, Patient patient, Appeal appeal, List<PersonShortDto> personShorts, GetEmployeeStatusAndPositionShortDtoResp statusAndPosition) {
        log.debug("[getGetAppealInfoResp request]");
        return doctorAppealMapper.getGetAppealInfoResp(
                doctor, patient.getPersonId(), appeal, personShorts, statusAndPosition);
    }

    @Override
    public GetAppealFullInfoResp getAppealFullInfo(Long doctorId, Patient patient, Appeal appeal) {
        PersonShortDto personShortDto = null;
        PositionShortDto positionShortDto = null;

        DoctorShortDto doctorShortDto = doctorMapper.toDoctorShortDto(doctorId, personShortDto, positionShortDto);
        DiseaseDepShortDto diseaseDepShortDto = diseaseDepMapper.getDiseaseDepShortDto(appeal.getDiseaseDep());
        PatientShortDto patientShortDto = patientMapper.toPatientShortDto(patient, personShortDto);
        List<VisitFullDto> visits = visitMapper.getVisitsFullDto(appeal.getVisits(), doctorShortDto);

        return new GetAppealFullInfoResp(appeal.getId(), appeal.getStatus(), patientShortDto, diseaseDepShortDto, visits);
    }
}
