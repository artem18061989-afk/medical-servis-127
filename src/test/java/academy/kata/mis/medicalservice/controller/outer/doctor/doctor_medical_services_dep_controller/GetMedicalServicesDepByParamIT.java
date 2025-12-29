package academy.kata.mis.medicalservice.controller.outer.doctor.doctor_medical_services_dep_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS, value =
        "/scripts/controller/outer/doctor/doctor_medical_services_dep_controller/" +
                "GetMedicalServicesDepByParamIT.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS, value = "/scripts/clear.sql")
public class GetMedicalServicesDepByParamIT extends ContextIT {

    private final String accessToken = "Bearer token";

    @MockBean
    private JwtProvider jwtProvider;
    @MockBean
    private StructureFeignClient structureFeignClient;

    //пагинация, фильтр по enable на уровне мед. услуги и отделения
    @Test
    void getMedicalServicesDepByParam_success() throws Exception {
        long doctorId = 10L;
        UUID doctorUuid = entityManager.find(Doctor.class, doctorId).getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();

        setJwtToken(doctorUuid, jwtInfoToken);

        when(structureFeignClient.getEmployeeStatusByEmployeeId(doctorId))
                .thenReturn(new GetEmployeeStatusDto(doctorId, "WORK")
                );

        mockMvc.perform(get("/api/medical/doctor/service/dep/{doctorId}", doctorId)
                        .param("page", "2")
                        .param("size", "2")
                        .param("usableStatus", "ENABLE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(4))
                .andExpect(jsonPath("$.services.length()").value(2))
                //первая запись
                .andExpect(jsonPath("$.services[0].name").value("Primary care " +
                        "and family Medicine"))
                .andExpect(jsonPath("$.services[0].identifier").value("IUTP-57"))
                .andExpect(jsonPath("$.services[0].usableStatus").value("ENABLE"))
                .andExpect(jsonPath("$.services[0].serviceId").value(38))
                //вторая запись
                .andExpect(jsonPath("$.services[1].name").value("Vaccination and " +
                        "travel medicine"))
                .andExpect(jsonPath("$.services[1].identifier").value("VACC-23"))
                .andExpect(jsonPath("$.services[1].usableStatus").value("ENABLE"))
                .andExpect(jsonPath("$.services[1].serviceId").value(32));

        verify(structureFeignClient).getEmployeeStatusByEmployeeId(doctorId);
    }

    //фильтр по названию мед. услуги
    @Test
    void getMedicalServicesDepByParam_byServiceName_success() throws Exception {
        long doctorId = 10L;
        UUID doctorUuid = entityManager.find(Doctor.class, doctorId).getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();

        setJwtToken(doctorUuid, jwtInfoToken);

        when(structureFeignClient.getEmployeeStatusByEmployeeId(doctorId))
                .thenReturn(new GetEmployeeStatusDto(doctorId, "WORK")
                );

        mockMvc.perform(get("/api/medical/doctor/service/dep/{doctorId}", doctorId)
                        .param("serviceName", "MEDICINE")
                        .param("identifier", "")
                        .param("usableStatus", "ENABLE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(2))
                //первая запись
                .andExpect(jsonPath("$.services[0].name").value("Primary care " +
                        "and family Medicine"))
                .andExpect(jsonPath("$.services[0].identifier").value("IUTP-57"))
                .andExpect(jsonPath("$.services[0].usableStatus").value("ENABLE"))
                .andExpect(jsonPath("$.services[0].serviceId").value(38))
                //вторая запись
                .andExpect(jsonPath("$.services[1].name").value("Vaccination and " +
                        "travel medicine"))
                .andExpect(jsonPath("$.services[1].identifier").value("VACC-23"))
                .andExpect(jsonPath("$.services[1].usableStatus").value("ENABLE"))
                .andExpect(jsonPath("$.services[1].serviceId").value(32));

        verify(structureFeignClient).getEmployeeStatusByEmployeeId(doctorId);
    }

    //фильтр по идентификатору
    @Test
    void getMedicalServicesDepByParam_byServiceIdentifier_success() throws Exception {
        long doctorId = 10L;
        UUID doctorUuid = entityManager.find(Doctor.class, doctorId).getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();

        setJwtToken(doctorUuid, jwtInfoToken);

        when(structureFeignClient.getEmployeeStatusByEmployeeId(doctorId))
                .thenReturn(new GetEmployeeStatusDto(doctorId, "WORK")
                );

        mockMvc.perform(get("/api/medical/doctor/service/dep/{doctorId}", doctorId)
                        .param("serviceName", "")
                        .param("identifier", "iutp")
                        .param("usableStatus", "ENABLE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.services[0].name").value("Primary care " +
                        "and family Medicine"))
                .andExpect(jsonPath("$.services[0].identifier").value("IUTP-57"))
                .andExpect(jsonPath("$.services[0].usableStatus").value("ENABLE"))
                .andExpect(jsonPath("$.services[0].serviceId").value(38));

        verify(structureFeignClient).getEmployeeStatusByEmployeeId(doctorId);
    }

    //фильтрация по идентификатору и имени
    @Test
    void getMedicalServicesDepByParam_byServiceIdentifierAndName_success() throws Exception {
        long doctorId = 10L;
        UUID doctorUuid = entityManager.find(Doctor.class, doctorId).getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();

        setJwtToken(doctorUuid, jwtInfoToken);

        when(structureFeignClient.getEmployeeStatusByEmployeeId(doctorId))
                .thenReturn(new GetEmployeeStatusDto(doctorId, "WORK")
                );

        mockMvc.perform(get("/api/medical/doctor/service/dep/{doctorId}", doctorId)
                        .param("serviceName", "mEDic")
                        .param("identifier", "vAc")
                        .param("order", "", "", "")
                        .param("usableStatus", "ENABLE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.services[0].name").value("Vaccination" +
                        " and travel medicine"))
                .andExpect(jsonPath("$.services[0].identifier").value("VACC-23"))
                .andExpect(jsonPath("$.services[0].usableStatus").value("ENABLE"))
                .andExpect(jsonPath("$.services[0].serviceId").value(32));

        verify(structureFeignClient).getEmployeeStatusByEmployeeId(doctorId);
    }

    //проверка сортировки
    @Test
    void getMedicalServicesDepByParam_checkOrder_success() throws Exception {
        long doctorId = 11L;
        UUID doctorUuid = entityManager.find(Doctor.class, doctorId).getUserId();
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        setJwtToken(doctorUuid, jwtInfoToken);

        when(structureFeignClient.getEmployeeStatusByEmployeeId(doctorId))
                .thenReturn(new GetEmployeeStatusDto(doctorId, "WORK"));

        mockMvc.perform(get("/api/medical/doctor/service/dep/{doctorId}", doctorId)
                        .param("order", "NAME_ASC")
                        .param("order", "IDENTIFIER_DESC")
                        .param("usableStatus", "ENABLE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(4))
                .andExpect(jsonPath("$.services[0].name").value("Allergy Testing and Treatment"))
                .andExpect(jsonPath("$.services[0].identifier").value("ALTT-25"))
                .andExpect(jsonPath("$.services[1].name").value("Allergy Testing and Treatment"))
                .andExpect(jsonPath("$.services[1].identifier").value("ALTT-24"))
                .andExpect(jsonPath("$.services[2].name").value("Cardiology Consultation"))
                .andExpect(jsonPath("$.services[2].identifier").value("CACO-25"))
                .andExpect(jsonPath("$.services[3].name").value("X-Ray Diagnostics"))
                .andExpect(jsonPath("$.services[3].identifier").value("XRDI-20"));

        verify(structureFeignClient).getEmployeeStatusByEmployeeId(doctorId);
    }


    //Все ок, но не удалось найти ничего из-за identifier и serviceName
    @Test
    void getMedicalServicesDepByParam_NoMedService_success() throws Exception {
        long doctorId = 1L;
        UUID doctorUuid = entityManager.find(Doctor.class, doctorId).getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();

        setJwtToken(doctorUuid, jwtInfoToken);

        when(structureFeignClient.getEmployeeStatusByEmployeeId(doctorId))
                .thenReturn(new GetEmployeeStatusDto(doctorId, "WORK")
                );

        mockMvc.perform(get("/api/medical/doctor/service/dep/{doctorId}", doctorId)
                        .param("serviceName", "non-existent-name")
                        .param("identifier", "non-existent-identifier")
                        .param("usableStatus", "ENABLE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(0))
                .andExpect(jsonPath("$.services").isEmpty());

        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeId(doctorId);
    }

    //дефолтные page и size
    @Test
    void getMedicalServicesDepByParam_defaultPageSize_success() throws Exception {
        long doctorId = 10L;
        UUID doctorUuid = entityManager.find(Doctor.class, doctorId).getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();

        setJwtToken(doctorUuid, jwtInfoToken);

        when(structureFeignClient.getEmployeeStatusByEmployeeId(doctorId))
                .thenReturn(new GetEmployeeStatusDto(doctorId, "WORK")
                );

        mockMvc.perform(get("/api/medical/doctor/service/dep/{doctorId}", doctorId)
                        .param("usableStatus", "ENABLE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(4))
                .andExpect(jsonPath("$").isMap())
                .andExpect(jsonPath("$.services.length()").value(4));

        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeId(doctorId);
    }

    //некорректный параметр page и size
    @ParameterizedTest
    @CsvSource({"0, 10", "-5, 10", "2, -1", "2, 200"})
    void getMedicalServicesDepByParam_wrongPageSize_failure(int page, int size) throws Exception {
        long doctorId = 1L;

        mockMvc.perform(get("/api/medical/doctor/service/dep/{doctorId}", doctorId)
                        .param("page", String.valueOf(page))
                        .param("size", String.valueOf(size))
                        .param("usableStatus", "ENABLE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken))
                .andExpect(status().isBadRequest());
    }


    /// /////////////////////
    /// Стандартные тесты ///
    /// /////////////////////

    //Доктор есть в базе данных
    @ParameterizedTest
    @ValueSource(longs = {10000L, 10001L})
    void doctorIsPresentInDb_failure(Long doctorId) throws Exception {
        UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        JwtAuthentication jwtInfoToken = new JwtAuthentication();

        setJwtToken(userId, jwtInfoToken);

        mockMvc.perform(get("/api/medical/doctor/service/dep/{doctorId}", doctorId)
                        .param("usableStatus", "ENABLE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken))
                .andExpect(status().isNotFound());

        verifyNoInteractions(structureFeignClient);
    }

    //Авторизованный пользователь является переданным доктором
    @Test
    void getMedicalServicesDepByParam_isAuthUserDoctor_failure() throws Exception {
        UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        long doctorId = 1L;

        JwtAuthentication jwtInfoToken = new JwtAuthentication();

        setJwtToken(userId, jwtInfoToken);

        mockMvc.perform(get("/api/medical/doctor/service/dep/{doctorId}", doctorId)
                        .param("usableStatus", "ENABLE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(structureFeignClient);
    }

    //    //Переданный доктор имеет статус работающего в structure-service
    @Test
    void getMedicalServicesDepByParam_hasDoctorStatusWork_failure() throws Exception {
        long doctorId = 1L;
        Doctor doctor = entityManager.find(Doctor.class, doctorId);

        JwtAuthentication jwtInfoToken = new JwtAuthentication();

        setJwtToken(doctor.getUserId(), jwtInfoToken);

        when(structureFeignClient.getEmployeeStatusByEmployeeId(doctorId))
                .thenReturn(new GetEmployeeStatusDto(1L, EmployeeStatus.FIRED.name()));

        mockMvc.perform(get("/api/medical/doctor/service/dep/{doctorId}", doctorId)
                        .param("usableStatus", "ENABLE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken))
                .andExpect(status().isBadRequest());

        verify(structureFeignClient).getEmployeeStatusByEmployeeId(doctorId);
    }

    private void setJwtToken(UUID doctorId, JwtAuthentication jwtInfoToken) throws Exception {
        jwtInfoToken.setUserId(doctorId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);
    }
}