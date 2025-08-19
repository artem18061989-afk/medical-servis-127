package academy.kata.mis.medicalservice.controller.outer.doctor.doctor_samples_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.model.exception.BusinessValidationException;
import academy.kata.mis.medicalservice.model.exception.EmployeeStatusException;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.jdbc.Sql;

import java.util.Set;
import java.util.UUID;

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
                                .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sample.id").value(testSampleId))
                .andExpect(jsonPath("$.sample.name").value("Sample 1"))
                .andExpect(jsonPath("$.sample.description").value("Desc 1"))
                .andExpect(jsonPath("$.sample.diseaseDep.diseaseDepId").value(100))
                .andExpect(jsonPath("$.sample.diseaseDep.diseaseId").value(1))
                .andExpect(jsonPath("$.sample.diseaseDep.name").value("Disease"))
                .andExpect(jsonPath("$.sample.diseaseDep.identifier").value("DIS-001"))
                .andExpect(jsonPath("$.sample.medicalServicesDep[0].serviceDepId").value(50))
                .andExpect(jsonPath("$.sample.medicalServicesDep[0].serviceId").value(50))
                .andExpect(jsonPath("$.sample.medicalServicesDep[0].name").value("Therapy"))
                .andExpect(jsonPath("$.sample.medicalServicesDep[0].identifier").value("SRV-001"));

        verify(jwtProvider, times(1)).getTokenFromRequest(accessToken);
        verify(jwtProvider, times(1)).validateAccessToken("token");
        verify(jwtProvider, times(1)).getAuthentication("token");
        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeId(testDoctorId);
        verifyNoInteractions(personFeignClient);
    }

    @Test
    void doctorAuthorizedCheck() throws Exception {
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(UUID.randomUUID());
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
                                .header("Authorization", accessToken))
                .andExpect(status().isUnauthorized())
                .andExpect(result -> Assertions.assertTrue(
                        result.getResolvedException() instanceof AuthException));

        verify(jwtProvider, times(1)).getTokenFromRequest(accessToken);
        verify(jwtProvider, times(1)).validateAccessToken("token");
        verify(jwtProvider, times(1)).getAuthentication("token");
        verifyNoInteractions(structureFeignClient);
        verifyNoInteractions(personFeignClient);
    }

    @Test
    void doctorNotWorkingStatus() throws Exception {

        Doctor doctor = doctorService.findDoctorById(testDoctorId);
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(doctor.getUserId());
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);
        when(structureFeignClient.getEmployeeStatusByEmployeeId(testDoctorId))
                .thenReturn(new GetEmployeeStatusDto(testDoctorId, "левый статус"));

        mockMvc.perform(
                        get("/api/medical/doctor/sample/specific")
                                .param("doctorId", testDoctorId.toString())
                                .param("sampleId", testSampleId.toString())
                                .header("Authorization", accessToken))
                .andExpect(status().isForbidden())
                .andExpect(result -> Assertions.assertTrue(
                        result.getResolvedException() instanceof EmployeeStatusException));

        verify(jwtProvider, times(1)).getTokenFromRequest(accessToken);
        verify(jwtProvider, times(1)).validateAccessToken("token");
        verify(jwtProvider, times(1)).getAuthentication("token");
        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeId(testDoctorId);
        verifyNoInteractions(personFeignClient);
    }

    @Test
    void diseaseDisabledInDirectory() throws Exception {
        Long sampleWithDisabledDisease = 3L;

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

    @Test
    void sampleFromOtherDep() throws Exception {
        Long sampleFromOtherDep = 4L;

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
                                .param("sampleId", sampleFromOtherDep.toString())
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
    void nullEmployeeStatus() throws Exception {
        Doctor doctor = doctorService.findDoctorById(testDoctorId);
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(doctor.getUserId());
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);
        when(structureFeignClient.getEmployeeStatusByEmployeeId(testDoctorId)).thenReturn(null);

        mockMvc.perform(
                        get("/api/medical/doctor/sample/specific")
                                .param("doctorId", testDoctorId.toString())
                                .param("sampleId", testSampleId.toString())
                                .header("Authorization", accessToken))
                .andExpect(status().isForbidden())
                .andExpect(result -> Assertions.assertTrue(
                        result.getResolvedException() instanceof EmployeeStatusException));

        verify(jwtProvider, times(1)).getTokenFromRequest(accessToken);
        verify(jwtProvider, times(1)).validateAccessToken("token");
        verify(jwtProvider, times(1)).getAuthentication("token");
        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeId(testDoctorId);
        verifyNoInteractions(personFeignClient);
    }

    @Test
    void nullDiseaseDep() throws Exception {
        Long sampleIdWithNullDiseaseDep = 5L;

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
                                .param("sampleId", sampleIdWithNullDiseaseDep.toString())
                                .header("Authorization", accessToken))
                .andExpect(status().isNotFound()) // ожидается HTTP 404
                .andExpect(result -> Assertions.assertTrue(
                        result.getResolvedException() instanceof NotFoundException));

        verify(jwtProvider, times(1)).getTokenFromRequest(accessToken);
        verify(jwtProvider, times(1)).validateAccessToken("token");
        verify(jwtProvider, times(1)).getAuthentication("token");
        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeId(testDoctorId);
        verifyNoInteractions(personFeignClient);
    }
}