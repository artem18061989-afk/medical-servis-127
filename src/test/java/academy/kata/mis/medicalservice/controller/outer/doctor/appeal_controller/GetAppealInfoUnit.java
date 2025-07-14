package academy.kata.mis.medicalservice.controller.outer.doctor.appeal_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetEmployeeStatusAndPositionShortDtoResp;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.*;
import academy.kata.mis.medicalservice.model.entity.directory.Disease;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.exception.AppealNotFoundException;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.model.exception.BusinessValidationException;
import academy.kata.mis.medicalservice.model.exception.PatientNotFoundException;
import academy.kata.mis.medicalservice.service.DoctorAppealBusinessService;
import academy.kata.mis.medicalservice.service.DoctorAppealService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

public class GetAppealInfoUnit extends ContextIT {

    @MockBean
    private StructureFeignClient structureFeignClient;

    @MockBean
    private DoctorAppealService doctorAppealService;

    @Autowired
    private DoctorAppealBusinessService doctorAppealBusinessService;


    @Test
    void getAppealInfo_doctorNotFound() {
        long doctorId = 1001L;
        long appealId = 1L;
        long patientId = 150L;
        UUID doctorUuid = UUID.fromString("63fcae3f-ae3c-48e8-b073-b91a2af624b5");

        JwtAuthentication auth = new JwtAuthentication();
        auth.setUserId(doctorUuid);
        SecurityContextHolder.getContext().setAuthentication(auth);

        when(doctorAppealService.getDoctorByEmployeeId(doctorId)).thenReturn(null);

        AuthException exception = assertThrows(AuthException.class,
                () -> doctorAppealBusinessService.getAppealInfo(appealId, doctorId, patientId));

        assertEquals("doctor does not exist || UUID does not match", exception.getMessage());
    }

    @Test
    void getAppealInfo_patientNotFound() {
        long doctorId = 1001L;
        long appealId = 1L;
        long patientId = 150L;
        UUID doctorUuid = UUID.fromString("63fcae3f-ae3c-48e8-b073-b91a2af624b5");

        JwtAuthentication auth = new JwtAuthentication();
        auth.setUserId(doctorUuid);
        SecurityContextHolder.getContext().setAuthentication(auth);

        Doctor doctor = Doctor.builder()
                .employeeId(doctorId)
                .userId(doctorUuid)
                .department(Department.builder()
                        .medicalOrganization(MedicalOrganization.builder()
                                .medicalOrganizationId(1L)
                                .build())
                        .build())
                .build();

        Patient invalidPatient = Patient.builder()
                .personId(0L)
                .build();

        when(doctorAppealService.getDoctorByEmployeeId(doctorId)).thenReturn(doctor);
        when(doctorAppealService.getPatientByPersonId(patientId)).thenReturn(invalidPatient);

        PatientNotFoundException exception = assertThrows(PatientNotFoundException.class,
                () -> doctorAppealBusinessService.getAppealInfo(appealId, doctorId, patientId));

        assertEquals("patient with id " + patientId + " not found", exception.getMessage());
    }

    @Test
    void getAppealInfo_appealNotBelongsToPatient() {
        long doctorId = 1001L;
        long appealId = 1L;
        long patientId = 150L;
        UUID doctorUuid = UUID.fromString("63fcae3f-ae3c-48e8-b073-b91a2af624b5");

        JwtAuthentication auth = new JwtAuthentication();
        auth.setUserId(doctorUuid);
        SecurityContextHolder.getContext().setAuthentication(auth);

        Doctor doctor = Doctor.builder()
                .employeeId(doctorId)
                .userId(doctorUuid)
                .department(Department.builder()
                        .medicalOrganization(MedicalOrganization.builder()
                                .medicalOrganizationId(1L)
                                .build())
                        .build())
                .build();

        Patient patient = Patient.builder()
                .personId(patientId)
                .medicalOrganization(MedicalOrganization.builder()
                        .medicalOrganizationId(1L)
                        .build())
                .appeals(new HashSet<>())
                .build();

        Appeal appeal = Appeal.builder()
                .id(appealId)
                .build();

        when(doctorAppealService.getDoctorByEmployeeId(doctorId)).thenReturn(doctor);
        when(doctorAppealService.getPatientByPersonId(patientId)).thenReturn(patient);
        when(doctorAppealService.getAppealById(appealId)).thenReturn(appeal);

        AppealNotFoundException exception = assertThrows(AppealNotFoundException.class,
                () -> doctorAppealBusinessService.getAppealInfo(appealId, doctorId, patientId));

        assertEquals("appeal with id " + appealId + " not found", exception.getMessage());
    }

    @Test
    void getAppealInfo_doctorFired() {
        long doctorId = 1001L;
        long appealId = 1L;
        long patientId = 150L;
        UUID doctorUuid = UUID.fromString("63fcae3f-ae3c-48e8-b073-b91a2af624b5");

        JwtAuthentication auth = new JwtAuthentication();
        auth.setUserId(doctorUuid);
        SecurityContextHolder.getContext().setAuthentication(auth);

        Doctor doctor = Doctor.builder()
                .employeeId(doctorId)
                .personId(2001L)
                .userId(doctorUuid)
                .department(Department.builder()
                        .departmentId(10L)
                        .medicalOrganization(MedicalOrganization.builder()
                                .medicalOrganizationId(1L)
                                .build())
                        .build())
                .build();

        Patient patient = Patient.builder()
                .personId(patientId)
                .userId(UUID.fromString("def6ad34-fb99-4a28-bafe-29287dd5e8eb"))
                .appeals(new HashSet<>())
                .medicalOrganization(MedicalOrganization.builder()
                        .medicalOrganizationId(1L)
                        .build())
                .build();

        Appeal appeal = Appeal.builder()
                .id(appealId)
                .status(AppealStatus.OPEN)
                .patient(patient)
                .diseaseDep(DiseaseDep.builder()
                        .id(6L)
                        .disease(Disease.builder()
                                .diseaseId(6L)
                                .name("name6")
                                .identifier("identifier6")
                                .build())
                        .build())
                .build();

        patient.getAppeals().add(appeal);

        when(doctorAppealService.getDoctorByEmployeeId(doctorId)).thenReturn(doctor);
        when(doctorAppealService.getPatientByPersonId(patientId)).thenReturn(patient);
        when(doctorAppealService.getAppealById(appealId)).thenReturn(appeal);
        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(doctorId))
                .thenReturn(new GetEmployeeStatusAndPositionShortDtoResp(
                        EmployeeStatus.FIRED,
                        new PositionShortDto(1, "MEDICAL_STAFF")));

        BusinessValidationException exception = assertThrows(BusinessValidationException.class,
                () -> doctorAppealBusinessService.getAppealInfo(appealId, doctorId, patientId));

        assertEquals("doctor status is FIRED", exception.getMessage());
    }
}
