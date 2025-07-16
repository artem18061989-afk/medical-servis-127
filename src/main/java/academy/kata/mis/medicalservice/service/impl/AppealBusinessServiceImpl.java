package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetAppealInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetEmployeeStatusAndPositionShortDtoResp;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.mapper.DoctorAppealMapper;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.exception.BusinessValidationException;
import academy.kata.mis.medicalservice.service.AppealBusinessService;
import academy.kata.mis.medicalservice.service.AppealService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppealBusinessServiceImpl implements AppealBusinessService {

    private final AppealService appealService;
    private final StructureFeignClient structureFeignClient;
    private final PersonFeignClient personFeignClient;
    private final DoctorAppealMapper doctorAppealMapper;

    @Override
    public GetAppealInfoResp getAppealInfo(Doctor doctor, Patient patient, Appeal appeal) {
        log.debug("[getEmployeeStatusAndPositionShortDtoByEmployeeId request] id={}", doctor.getEmployeeId());
        GetEmployeeStatusAndPositionShortDtoResp statusAndPositionShortDtoResp =
                structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(doctor.getEmployeeId());

        if (statusAndPositionShortDtoResp.status().equals(EmployeeStatus.FIRED)) {
            log.info("doctor status is FIRED");
            throw new BusinessValidationException("doctor status is FIRED");
        }
        Set<Long> personIds = Set.of(doctor.getPersonId(), patient.getPersonId());

        log.debug("[getPersonShortDtos] doctorPersonId={},patientPersonId={}", doctor.getPersonId(), patient.getPersonId());
        List<PersonShortDto> personShortDtos = personFeignClient.getPersonShortDtos(personIds);

        log.debug("[getGetAppealInfoResp request]");
        GetAppealInfoResp response = doctorAppealMapper.getGetAppealInfoResp(
                doctor, patient.getPersonId(), appeal, personShortDtos, statusAndPositionShortDtoResp);
        log.debug("[getGetAppealInfoResp response] response ={}", response);
        return response;
    }

    @Override
    public Appeal getAppealById(Long appealId) {
        return appealService.getAppealById(appealId);
    }
}
