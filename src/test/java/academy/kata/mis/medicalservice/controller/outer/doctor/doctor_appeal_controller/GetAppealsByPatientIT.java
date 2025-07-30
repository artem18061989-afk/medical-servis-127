package academy.kata.mis.medicalservice.controller.outer.doctor.doctor_appeal_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.*;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.hamcrest.core.Is;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, value = "/scripts/controller/outer/doctor/doctor_appeal_controller/GetAppealsByPatient.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD, value = "/scripts/clear.sql")
public class GetAppealsByPatientIT extends ContextIT {
    @MockBean
    private JwtProvider jwtProvider;
    @MockBean
    private StructureFeignClient structureFeignClient;
    @Autowired
    private DoctorService doctorService;
    private final String accessToken = "Bearer token";
    private final Long testDoctorId = 1002L;
    private final Long testPatientId = 2001L;

    // 1. Тест работы контроллера при валидных параметрах.
    @Test
    void getAppealsByPatient_success() throws Exception {
        Doctor doctor = doctorService.findDoctorById(testDoctorId);
        UUID userId = doctor.getUserId();
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);
        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);
        when(structureFeignClient.getEmployeeStatusByEmployeeIds(Set.of(testDoctorId)))
                .thenReturn(List.of(new GetEmployeeStatusDto(testDoctorId, "WORK")));
        mockMvc.perform(
                        get("/api/medical/doctor/appeal/patient")
                                .param("doctorId", testDoctorId.toString())
                                .param("patientId", testPatientId.toString())
                                .param("size", "20")
                                .param("page", "1")
                                .param("status", "OPEN")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.appeals.length()", Is.is(1)))
                .andExpect(jsonPath("$.appeals[0].appealId", Is.is(1)))
                .andExpect(jsonPath("$.appeals[0].status", Is.is("OPEN")));
        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeIds(Set.of(testDoctorId));
        verify(jwtProvider, times(1)).getTokenFromRequest(accessToken);
        verify(jwtProvider, times(1)).validateAccessToken("token");
        verify(jwtProvider, times(1)).getAuthentication("token");
    }

    // 2.1 Неавторизованный доступ (статус 401).
    @Test
    void getAppealsByPatient_unauthorized() throws Exception {
        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(false);
        mockMvc.perform(
                        get("/api/medical/doctor/appeal/patient")
                                .param("doctorId", testDoctorId.toString())
                                .param("patientId", testPatientId.toString())
                                .header("Authorization", accessToken))
                .andExpect(status().isUnauthorized());
    }

    // 2.2 Отсутствие прав (роль PATIENT вместо DOCTOR).
    @Test
    void getAppealsByPatient_forbidden() throws Exception {
        Doctor doctor = doctorService.findDoctorById(testDoctorId);
        UUID userId = doctor.getUserId();
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT")));
        jwtInfoToken.setAuthenticated(true);
        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);
        mockMvc.perform(
                        get("/api/medical/doctor/appeal/patient")
                                .param("doctorId", testDoctorId.toString())
                                .param("patientId", testPatientId.toString())
                                .header("Authorization", accessToken))
                .andExpect(status().isForbidden());
    }

    // 3. Тест статуса работника WORK у авторизованного доктора
    @Test
    void doctorWorkingStatus() throws Exception {
        Doctor doctor = doctorService.findDoctorById(testDoctorId);
        UUID userId = doctor.getUserId();
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);
        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);
        when(structureFeignClient.getEmployeeStatusByEmployeeIds(Set.of(testDoctorId)))
                .thenReturn(List.of(new GetEmployeeStatusDto(testDoctorId, "WORK")));

        mockMvc.perform(
                        get("/api/medical/doctor/appeal/patient")
                                .param("doctorId", testDoctorId.toString())
                                .param("patientId", testPatientId.toString())
                                .param("size", "20")
                                .param("page", "1")
                                .param("status", "OPEN")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken))
                .andExpect(status().isOk());

        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeIds(Set.of(testDoctorId));
        verify(jwtProvider, times(1)).getTokenFromRequest(accessToken);
        verify(jwtProvider, times(1)).validateAccessToken("token");
        verify(jwtProvider, times(1)).getAuthentication("token");
    }
}