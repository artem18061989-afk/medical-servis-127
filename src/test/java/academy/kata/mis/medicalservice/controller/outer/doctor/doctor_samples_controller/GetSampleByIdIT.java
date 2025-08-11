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

    // 1. Успешный запрос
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
                // Проверяем описание шаблона
                .andExpect(jsonPath("$.sample.description").exists())
                // Проверяем ID заболевания в шаблоне
                .andExpect(jsonPath("$.sample.diseaseDep.diseaseDepId").value(100))
                // Проверяем что есть хотя бы одна медицинская услуга
                .andExpect(jsonPath("$.sample.medicalServicesDep").isArray())
                .andExpect(jsonPath("$.sample.medicalServicesDep[0].serviceDepId").value(50));
        // Проверяем вызовы моков:
        verify(jwtProvider, times(1)).getTokenFromRequest(accessToken);
        verify(jwtProvider, times(1)).validateAccessToken("token");
        verify(jwtProvider, times(1)).getAuthentication("token");
        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeId(testDoctorId);
        verifyNoInteractions(personFeignClient);
    }

    // 2. Доктор не найден
    @Test
    void doctorNotFound() throws Exception {
        Long invalidDoctorId = 9999L;
        // Добавляем моки для успешной авторизации (как в success-тесте)
        Doctor mockDoctor = doctorService.findDoctorById(testDoctorId); // Используем реального доктора для userId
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

    // 3. Шаблон из другого отделения
    @Test
    void sampleFromAnotherDepartment() throws Exception {
        Long sampleIdFromOtherDep = 4L; // шаблон из department_id=20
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

    // 4. Неавторизованный доступ (статус 401)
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

    // 5. Неправильная роль (PATIENT вместо DOCTOR)
    @Test
    void invalidRole() throws Exception {
        Doctor doctor = doctorService.findDoctorById(testDoctorId);
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(doctor.getUserId());
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT"))); // исправил ИИ: Указана невалидная роль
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

    // 6. Статус работника не-WORK у авторизованного доктора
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

    // 7. Заболевание имеет статус DISABLE в справочнике
    @Test
    void diseaseDisabledInDirectory() throws Exception {
        // Используем SQL-скрипт для создания DISABLE заболевания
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
}