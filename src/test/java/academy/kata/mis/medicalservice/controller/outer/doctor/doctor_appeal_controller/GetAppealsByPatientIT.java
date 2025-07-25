package academy.kata.mis.medicalservice.controller.outer.doctor.doctor_appeal_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.*;
import academy.kata.mis.medicalservice.model.entity.directory.Disease;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.service.PatientService;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.hamcrest.core.Is;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
    @MockBean
    private DoctorService doctorService;
    @MockBean
    private PatientService patientService;

    private final String accessToken = "Bearer token";
    private final Long testDoctorId = 1002L;
    private final Long testPatientId = 2001L;
    private final Long testOrganizationId = 3001L; // ID медицинской организации

    // 1. Тест работы контроллера при валидных параметрах.
    @Test
    void getAppealsByPatient_success() throws Exception {
        // 1. Общий тест. Проверка входных и выходных данных.
        // 1.1 Создается тестовый UUID пользователя (базовая сущность для надстройки персоны, пациента и работника)
        UUID userId = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");

        // 1.2. Мок аутентификации
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);


        // Моки сущностей.

        // мок-организации
        MedicalOrganization mockOrganization = MedicalOrganization.builder()
                .medicalOrganizationId(testOrganizationId)
                .build();
        // Доктор
        Doctor mockDoctor = Doctor.builder()
                .employeeId(testDoctorId)
                .userId(userId) // Совпадает с JWT
                .department(Department.builder()
                        .medicalOrganization(mockOrganization) // Важная связь с организацией
                        .build())
                .build();
        when(doctorService.findDoctorByEmployeeId(testDoctorId))
                .thenReturn(Optional.of(mockDoctor));
        //  Настройка Mock статуса доктора
        when(structureFeignClient.getEmployeeStatusByEmployeeIds(Set.of(testDoctorId)))
                .thenReturn(List.of(new GetEmployeeStatusDto(testDoctorId, "WORK")));

        // Пациент
        // 4. Создание мок-пациента
        Patient mockPatient = Patient.builder()
                .personId(testPatientId)
                .medicalOrganization(mockOrganization) // Та же организация
                .build();
        when(patientService.findPatientById(testPatientId))
                .thenReturn(Optional.of(mockPatient));
        // 5. Создание мок-обращений
        Set<Appeal> mockAppeals = Set.of(
                Appeal.builder()
                        .id(1L)
                        .status(AppealStatus.OPEN)
                        .patient(mockPatient) // Связь с пациентом
                        .diseaseDep(DiseaseDep.builder()
                                .id(1L)
                                .disease(Disease.builder()
                                        .diseaseId(1L) // или другой ID
                                        .name("Грипп")
                                        .identifier("J10")
                                        .build()) // обязательное поле
                                .usableStatus(UsableStatus.ENABLE) // обязательное поле (существующее значение из enum  + оно же должно записываться через скрипт.sql)
                                .department(Department.builder()
                                        .departmentId(1L)
                                        .medicalOrganization(mockOrganization) // из предыдущего кода
                                        .build()) // обязательное поле
                                .build()) // Обязательное поле
                        .createDate(LocalDate.now()) // Обязательное поле
                        .build(),
                Appeal.builder()
                        .id(5L)
                        .status(AppealStatus.CLOSED)
                        .patient(mockPatient)
                        .diseaseDep(new DiseaseDep())
                        .createDate(LocalDate.now())
                        .build()
        );

        // 1.4. Выполняется HTTP GET запрос к тестируемому эндпоинту, проверяется статус и структура JSON ответа:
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
                .andExpect(jsonPath("$.appeals.length()", Is.is(1))) // Проверка количества обращений (должно вернуться только OPEN обращение)
                .andExpect(jsonPath("$.appeals[0].appealId", Is.is(1)))
                .andExpect(jsonPath("$.appeals[0].status", Is.is("OPEN"))); // можно передать ENUM.name()

        //1.5 Проверяется, что mock-методы были вызваны ожидаемое количество раз
        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeIds(Set.of(testDoctorId));
        verify(doctorService, times(1)).findDoctorByEmployeeId(testDoctorId);
        verify(patientService, times(1)).findPatientById(testPatientId);
    }

    // 2. Тесты аутентификации:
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
        UUID userId = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT"))); // Нет роли DOCTOR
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

    // 3. Тест отсутствия статуса работника WORK у авторизованного доктора (ожидает исключение из контроллера и проверяет его тип)
    @Test
    void doctorNotWorking() throws Exception {
        UUID userId = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        // 3.1 Мок аутентификации (валидный)
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);
        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        // 3.2 Мок доктора (валидный)
        MedicalOrganization mockOrganization = MedicalOrganization.builder()
                .medicalOrganizationId(testOrganizationId)
                .build();
        Doctor mockDoctor = Doctor.builder()
                .employeeId(testDoctorId)
                .userId(userId)
                .department(Department.builder()
                        .medicalOrganization(mockOrganization)
                        .build())
                .build();
        when(doctorService.findDoctorByEmployeeId(testDoctorId))
                .thenReturn(Optional.of(mockDoctor));

        // 3.3 Мок пациента (валидный)
        Patient mockPatient = Patient.builder()
                .personId(testPatientId)
                .medicalOrganization(mockOrganization)
                .build();
        when(patientService.findPatientById(testPatientId))
                .thenReturn(Optional.of(mockPatient));

        // 3.4 Мок статуса доктора (НЕ WORK - не валидный)
        when(structureFeignClient.getEmployeeStatusByEmployeeIds(Set.of(testDoctorId)))
                .thenReturn(List.of(new GetEmployeeStatusDto(testDoctorId, "FIRED"))); // просто левый статус

        // 3.5 Выполнение запроса и проверка исключения
        try {
            mockMvc.perform(
                    get("/api/medical/doctor/appeal/patient")
                            .param("doctorId", testDoctorId.toString())
                            .param("patientId", testPatientId.toString())
                            .header("Authorization", accessToken));
            // 3.5.1 Если исключение не было выброшено - тест провален
            fail("Ожидалось IllegalStateException, но исключение не было выброшено");
        } catch (Exception e) {
            // 3.5.2 Проверяем, что контроллером было выброшено правильное исключение
            assertTrue(e.getCause() instanceof IllegalStateException,
                    "Ожидалось IllegalStateException, но получено: " + e.getCause().getClass());
        }
        // 3.6 Проверка количества вызовов
        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeIds(Set.of(testDoctorId));
        verify(doctorService, times(1)).findDoctorByEmployeeId(testDoctorId);
        verify(patientService, times(1)).findPatientById(testPatientId);
    }
}