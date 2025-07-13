package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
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
import academy.kata.mis.medicalservice.service.DoctorAppealBusinessService;
import academy.kata.mis.medicalservice.service.DoctorAppealService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DoctorAppealBusinessServiceImpl implements DoctorAppealBusinessService {

    private final DoctorAppealService doctorAppealService;
    private final StructureFeignClient structureFeignClient;
    private final PersonFeignClient personFeignClient;
    private final DoctorAppealMapper doctorAppealMapper;

    @Override
    public GetAppealInfoResp getAppealInfo(Long appealId, Long doctorId, Long patientId) {
        log.debug("[getDoctorByEmployeeId request] employeeId={}", doctorId);
        Doctor doctorByEmployeeId = doctorAppealService.getDoctorByEmployeeId(doctorId);

        JwtAuthentication authentication = (JwtAuthentication) SecurityContextHolder.getContext().getAuthentication();
        UUID authUserId = (UUID) authentication.getPrincipal();
        log.debug("[getCurrentAuthUserName request] principal={}", authUserId);

        // доктор существует? авторизованный пользователь является переданным доктором?
        if (doctorByEmployeeId == null || !doctorByEmployeeId.getUserId().equals(authUserId)) {
            return emptyGetAppealInfoResp();
        }

        //id медицинской организации доктора
        long doctorMedicalOrganizationId = doctorByEmployeeId
                .getDepartment()
                .getMedicalOrganization()
                .getMedicalOrganizationId();

        log.debug("[getPatientByPersonId request] personId={}", patientId);
        Patient patientByPersonId = doctorAppealService.getPatientByPersonId(patientId);

        // пациент существует? доктор и пациент из одной организации?
        if ((patientByPersonId.getPersonId() == 0)
                || doctorMedicalOrganizationId != patientByPersonId.getMedicalOrganization().getMedicalOrganizationId())
            return emptyGetAppealInfoResp();

        log.debug("[getAppealById request] id={}", appealId);
        Appeal appealById = doctorAppealService.getAppealById(appealId);

        // обращение существует? обращение принадлежит пациенту?
        if ((appealById.getId() == null) || !patientByPersonId.getAppeals().contains(appealById))
            return emptyGetAppealInfoResp();

        log.debug("[getEmployeeStatusAndPositionShortDtoByEmployeeId request] id={}", doctorId);
        GetEmployeeStatusAndPositionShortDtoResp statusAndPositionShortDtoResp =
                structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(doctorId);

        // статус сотрудника EmployeeStatus.WORK?
        if (statusAndPositionShortDtoResp.status().equals(EmployeeStatus.FIRED)) return emptyGetAppealInfoResp();

        long doctorPersonId = doctorByEmployeeId.getPersonId();

        // list с персональным id для personFeignClient
        ArrayList<Long> personIds = new ArrayList<>();
        personIds.add(doctorPersonId);
        personIds.add(patientId);

        log.debug("[getPersonShortDtos] doctorPersonId={},patientPersonId={}", doctorPersonId, patientId);
        List<PersonShortDto> personShortDtos = personFeignClient.getPersonShortDtos(personIds);

        log.debug("[getGetAppealInfoResp request]");
        GetAppealInfoResp response = doctorAppealMapper.getGetAppealInfoResp(
                doctorByEmployeeId, patientId, appealById, personShortDtos, statusAndPositionShortDtoResp);
        log.debug("[getGetAppealInfoResp response] response ={}", response);
        return response;
    }

    private GetAppealInfoResp emptyGetAppealInfoResp() {
        return new GetAppealInfoResp(0, null, null, null, null);
    }

}
