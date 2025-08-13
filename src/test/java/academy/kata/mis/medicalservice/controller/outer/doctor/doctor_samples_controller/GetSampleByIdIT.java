package academy.kata.mis.medicalservice.controller.outer.doctor.doctor_samples_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.exception.BusinessValidationException;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.util.Set;
import java.util.UUID;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, value = "/scripts/controller/outer/doctor/doctor_samples_controller/GetSampleById.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD, value = "/scripts/clear.sql")
public class GetSampleByIdIT extends ContextIT {
    @MockBean
    private JwtProvider jwtProvider;
    @MockBean
    private StructureFeignClient structureFeignClient;
    @MockBean
    private PersonFeignClient personFeignClient;
    @Autowired
    private DoctorService doctorService;
    private final String accessToken = "Bearer token";
    private final Long testDoctorId = 1002L;
    private final Long testSampleId = 1L;

    @Test
    void getSampleById_success() throws Exception {
        Doctor doctor = doctorService.findDoctorById(testDoctorId);
        UUID userId = doctor.getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);
        when(structureFeignClient.getEmployeeStatusByEmployeeId(testDoctorId))
                .thenReturn(new GetEmployeeStatusDto(testDoctorId, "WORK"));

        mockMvc.perform(
                        get("/api/medical/doctor/sample/specific")
                                .param("doctorId", testDoctorId.toString())
                                .param("sampleId", testSampleId.toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sample.id").value(testSampleId))
                .andExpect(jsonPath("$.sample.name").exists())
                .andExpect(jsonPath("$.sample.description").exists())
                .andExpect(jsonPath("$.sample.diseaseDep.diseaseDepId").value(100))
                .andExpect(jsonPath("$.sample.medicalServicesDep").isArray())
                .andExpect(jsonPath("$.sample.medicalServicesDep[0].serviceDepId").value(50));

        verify(jwtProvider, times(1)).getTokenFromRequest(accessToken);
        verify(jwtProvider, times(1)).validateAccessToken("token");
        verify(jwtProvider, times(1)).getAuthentication("token");
        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeId(testDoctorId);
        verifyNoInteractions(personFeignClient);
    }

    @Test
    void doctorNotFound() throws Exception {
        Long invalidDoctorId = 9999L;

        Doctor mockDoctor = doctorService.findDoctorById(testDoctorId);
        UUID userId = mockDoctor.getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        get("/api/medical/doctor/sample/specific")
                                .param("doctorId", invalidDoctorId.toString())
                                .param("sampleId", testSampleId.toString())
                                .header("Authorization", accessToken))
                .andExpect(status().isNotFound());

        verify(jwtProvider, times(1)).getTokenFromRequest(accessToken);
        verify(jwtProvider, times(1)).validateAccessToken("token");
        verify(jwtProvider, times(1)).getAuthentication("token");
        verify(structureFeignClient, times(0)).getEmployeeStatusByEmployeeId(testDoctorId);
        verifyNoInteractions(personFeignClient);
    }

    @Test
    void sampleFromAnotherDepartment() throws Exception {
        Long sampleIdFromOtherDep = 4L;
        Doctor doctor = doctorService.findDoctorById(testDoctorId);
        UUID userId = doctor.getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);
        when(structureFeignClient.getEmployeeStatusByEmployeeId(testDoctorId))
                .thenReturn(new GetEmployeeStatusDto(testDoctorId, "WORK"));

        mockMvc.perform(
                        get("/api/medical/doctor/sample/specific")
                                .param("doctorId", testDoctorId.toString())
                                .param("sampleId", sampleIdFromOtherDep.toString())
                                .header("Authorization", accessToken))
                .andExpect(status().isBadRequest())
                .andExpect(result -> Assertions.assertTrue(
                        result.getResolvedException() instanceof BusinessValidationException));

        verify(jwtProvider, times(1)).getTokenFromRequest(accessToken);
        verify(jwtProvider, times(1)).validateAccessToken("token");
        verify(jwtProvider, times(1)).getAuthentication("token");
        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeId(testDoctorId);
        verifyNoInteractions(personFeignClient);
    }

    @Test
    void unauthorizedAccess() throws Exception {
        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(false);

        mockMvc.perform(
                        get("/api/medical/doctor/sample/specific")
                                .param("doctorId", testDoctorId.toString())
                                .param("sampleId", testSampleId.toString())
                                .header("Authorization", accessToken))
                .andExpect(status().isUnauthorized());

        verify(jwtProvider, times(1)).getTokenFromRequest(accessToken);
        verify(jwtProvider, times(1)).validateAccessToken("token");
        verify(jwtProvider, times(0)).getAuthentication("token");
        verify(structureFeignClient, times(0)).getEmployeeStatusByEmployeeId(testDoctorId);
        verifyNoInteractions(personFeignClient);
    }

    @Test
    void invalidRole() throws Exception {
        Doctor doctor = doctorService.findDoctorById(testDoctorId);
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(doctor.getUserId());
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT"))); // невалидная роль
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        get("/api/medical/doctor/sample/specific")
                                .param("doctorId", testDoctorId.toString())
                                .param("sampleId", testSampleId.toString())
                                .header("Authorization", accessToken))
                .andExpect(status().isForbidden());

        verify(jwtProvider, times(1)).getTokenFromRequest(accessToken);
        verify(jwtProvider, times(1)).validateAccessToken("token");
        verify(jwtProvider, times(1)).getAuthentication("token");
        verify(structureFeignClient, times(0)).getEmployeeStatusByEmployeeId(testDoctorId);
        verifyNoInteractions(personFeignClient);
    }

    @Test
    void doctorNotWorkingStatus() throws Exception {
        Doctor doctor = doctorService.findDoctorById(testDoctorId);
        UUID userId = doctor.getUserId();
        GetEmployeeStatusDto notWorkStatus = new GetEmployeeStatusDto(testDoctorId, "левый статус");
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(doctor.getUserId());
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);
        when(structureFeignClient.getEmployeeStatusByEmployeeId(testDoctorId)).thenReturn(notWorkStatus);

        mockMvc.perform(
                        get("/api/medical/doctor/sample/specific")
                                .param("doctorId", testDoctorId.toString())
                                .param("sampleId", testSampleId.toString())
                                .header("Authorization", accessToken))
                .andExpect(status().isBadRequest())
                .andExpect(result -> Assertions.assertEquals(jwtInfoToken.getUserId(), userId))
                .andExpect(result -> Assertions.assertNotNull(doctor))
                .andExpect(result -> assertNotNull(
                        result.getResolvedException(),
                        "Ожидалось, что контроллер бросит исключение при статусе " + notWorkStatus));

        verify(jwtProvider, times(1)).getTokenFromRequest(accessToken);
        verify(jwtProvider, times(1)).validateAccessToken("token");
        verify(jwtProvider, times(1)).getAuthentication("token");
        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeId(testDoctorId);
        verifyNoInteractions(personFeignClient);
    }

    @Test
    void diseaseDisabledInDirectory() throws Exception {
        Long sampleWithDisabledDisease = 3L; // в скрипте это DISABLE заболевание

        Doctor doctor = doctorService.findDoctorById(testDoctorId);
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(doctor.getUserId());
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);
        when(structureFeignClient.getEmployeeStatusByEmployeeId(testDoctorId))
                .thenReturn(new GetEmployeeStatusDto(testDoctorId, "WORK"));

        mockMvc.perform(
                        get("/api/medical/doctor/sample/specific")
                                .param("doctorId", testDoctorId.toString())
                                .param("sampleId", sampleWithDisabledDisease.toString())
                                .header("Authorization", accessToken))
                .andExpect(status().isBadRequest())
                .andExpect(result -> Assertions.assertTrue(
                        result.getResolvedException() instanceof BusinessValidationException));

        verify(jwtProvider, times(1)).getTokenFromRequest(accessToken);
        verify(jwtProvider, times(1)).validateAccessToken("token");
        verify(jwtProvider, times(1)).getAuthentication("token");
        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeId(testDoctorId);
        verifyNoInteractions(personFeignClient);
    }
}