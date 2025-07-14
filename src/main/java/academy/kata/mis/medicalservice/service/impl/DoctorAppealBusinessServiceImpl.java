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
import academy.kata.mis.medicalservice.model.exception.AppealNotFoundException;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.model.exception.BusinessValidationException;
import academy.kata.mis.medicalservice.model.exception.PatientNotFoundException;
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
    public GetAppealInfoResp getAppealInfo(Long appeal_id, Long doctor_id, Long patient_id) {
        log.debug("[getDoctorByEmployeeId request] employeeId={}", doctor_id);
        Doctor doctorByEmployeeId = doctorAppealService.getDoctorByEmployeeId(doctor_id);

        JwtAuthentication authentication = (JwtAuthentication) SecurityContextHolder.getContext().getAuthentication();
        UUID authUser_id = (UUID) authentication.getPrincipal();
        log.debug("[getCurrentAuthUserName request] principal={}", authUser_id);

        if (doctorByEmployeeId == null || !doctorByEmployeeId.getUserId().equals(authUser_id)) {
            throw new AuthException("doctor does not exist || UUID does not match");
        }

        long doctorMedicalOrganizationId = doctorByEmployeeId
                .getDepartment()
                .getMedicalOrganization()
                .getMedicalOrganizationId();

        log.debug("[getPatientByPersonId request] personId={}", patient_id);
        Patient patientByPersonId = doctorAppealService.getPatientByPersonId(patient_id);

        if ((patientByPersonId.getPersonId() == 0)
                || doctorMedicalOrganizationId != patientByPersonId.getMedicalOrganization().getMedicalOrganizationId())
            throw new PatientNotFoundException("patient with id " + patient_id + " not found");

        log.debug("[getAppealById request] id={}", appeal_id);
        Appeal appealById = doctorAppealService.getAppealById(appeal_id);

        if ((appealById.getId() == null) || !patientByPersonId.getAppeals().contains(appealById))
            throw new AppealNotFoundException("appeal with id " + appeal_id + " not found");

        log.debug("[getEmployeeStatusAndPositionShortDtoByEmployeeId request] id={}", doctor_id);
        GetEmployeeStatusAndPositionShortDtoResp statusAndPositionShortDtoResp =
                structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(doctor_id);

        if (statusAndPositionShortDtoResp.status().equals(EmployeeStatus.FIRED))
            throw new BusinessValidationException("doctor status is FIRED");

        long doctorPersonId = doctorByEmployeeId.getPersonId();

        ArrayList<Long> personIds = new ArrayList<>();
        personIds.add(doctorPersonId);
        personIds.add(patient_id);

        log.debug("[getPersonShortDtos] doctorPersonId={},patientPersonId={}", doctorPersonId, patient_id);
        List<PersonShortDto> personShortDtos = personFeignClient.getPersonShortDtos(personIds);

        log.debug("[getGetAppealInfoResp request]");
        GetAppealInfoResp response = doctorAppealMapper.getGetAppealInfoResp(
                doctorByEmployeeId, patient_id, appealById, personShortDtos, statusAndPositionShortDtoResp);
        log.debug("[getGetAppealInfoResp response] response ={}", response);
        return response;
    }
}
