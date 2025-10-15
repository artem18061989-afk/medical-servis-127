package academy.kata.mis.medicalservice.controller.outer.doctor.doctor_appeal_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;

import academy.kata.mis.medicalservice.util.JwtProvider;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.util.Set;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS, value = "/scripts/controller/outer/doctor/doctor_appeal_controller/GetAppealFullInfo.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS, value = "/scripts/clear.sql")
public class GetAppealFullInfoIT extends ContextIT {

    @MockBean
    private JwtProvider jwtProvider;
    @MockBean
    private StructureFeignClient structureFeignClient;
    @MockBean
    private PersonFeignClient personFeignClient;

    private static final String ACCESS_TOKEN = "Bearer token";
    private static final Long TEST_DOCTOR_ID = 1002L;
    private static final Long TEST_APPEAL_ID = 1L;

    private void setupValidJwt() throws JsonProcessingException {
        UUID doctorUuid = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(doctorUuid);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(ACCESS_TOKEN)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);
    }

    @Test
    void getAppealFullInfo_success() throws Exception {
        setupValidJwt();

        mockMvc.perform(
                        get("/api/medical/doctor/appeal/full-info")
                                .param("appealId", TEST_APPEAL_ID.toString())
                                .param("doctorId", TEST_DOCTOR_ID.toString())
                                .header("Authorization", ACCESS_TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.appealId").value(TEST_APPEAL_ID))
                .andExpect(jsonPath("$.appealStatus").value("OPEN"))
                // Пациент
                .andExpect(jsonPath("$.patient.patientId").value(2001))
                .andExpect(jsonPath("$.patient.person").value(nullValue()))
                // Заболевание
                .andExpect(jsonPath("$.disease.diseaseDepId").value(100))
                .andExpect(jsonPath("$.disease.diseaseId").value(1))
                .andExpect(jsonPath("$.disease.name").value("Грипп"))
                .andExpect(jsonPath("$.disease.identifier").value("FLU-001"))
                // Посещения
                .andExpect(jsonPath("$.visits").isArray())
                .andExpect(jsonPath("$.visits.length()").value(2))
                .andExpect(jsonPath("$.visits[*].visitId").value(containsInAnyOrder(300, 302)))
                .andExpect(jsonPath("$.visits[*].visitTime").value(containsInAnyOrder(
                        "2024-06-01T10:00:00", "2024-06-03T11:00:00")))
                // Доктор
                .andExpect(jsonPath("$.visits[*].doctor.doctorId").value(containsInAnyOrder(1002, 1002)))
                // person и position
                .andExpect(jsonPath("$.visits[*].doctor.person").value(everyItem(nullValue())))
                .andExpect(jsonPath("$.visits[*].doctor.position").value(everyItem(nullValue())))
                // Медицинские услуги
                .andExpect(jsonPath("$.visits[*].medicalServicesDep").isArray())
                // medicalServicesDep
                .andExpect(jsonPath("$.visits[0].medicalServicesDep").isArray())
                .andExpect(jsonPath("$.visits[1].medicalServicesDep").isArray())
                // количество услуг
                .andExpect(jsonPath("$.visits[*].medicalServicesDep.length()").value(containsInAnyOrder(2, 2)))
                // ServiceDepId
                .andExpect(jsonPath("$.visits[*].medicalServicesDep[*].serviceDepId").value(containsInAnyOrder(200, 201, 200, 201)))
                .andExpect(jsonPath("$.visits[*].medicalServicesDep[*].serviceId").value(containsInAnyOrder(500, 501, 500, 501)))
                .andExpect(jsonPath("$.visits[*].medicalServicesDep[*].name").value(containsInAnyOrder("Приём", "Анализ", "Приём", "Анализ")))
                .andExpect(jsonPath("$.visits[*].medicalServicesDep[*].identifier").value(containsInAnyOrder("CONS-001", "ANL-001", "CONS-001", "ANL-001")))
                // Money
                .andExpect(jsonPath("$.visits[*].medicalServicesDep[*].money").value(everyItem(nullValue())))
                // UsableStatus
                .andExpect(jsonPath("$.visits[*].medicalServicesDep[*].usableStatus").value(everyItem(is("ENABLE"))));

        verify(jwtProvider, times(1)).getTokenFromRequest(ACCESS_TOKEN);
        verify(jwtProvider, times(1)).validateAccessToken("token");
        verify(jwtProvider, times(1)).getAuthentication("token");
        verifyNoInteractions(structureFeignClient);
        verifyNoInteractions(personFeignClient);
    }

    // обращение не существует
    @Test
    void getAppealFullInfo_appealNotFound() throws Exception {
        setupValidJwt();

        mockMvc.perform(
                        get("/api/medical/doctor/appeal/full-info")
                                .param("appealId", "999999") // несуществующий
                                .param("doctorId", TEST_DOCTOR_ID.toString())
                                .header("Authorization", ACCESS_TOKEN)
                )
                .andExpect(status().isNotFound());
        verifyNoInteractions(structureFeignClient);
        verifyNoInteractions(personFeignClient);
    }

    @Test
    void getAppealFullInfo_unauthorized() throws Exception {
        when(jwtProvider.getTokenFromRequest(ACCESS_TOKEN)).thenReturn("invalid_token");
        when(jwtProvider.validateAccessToken("invalid_token")).thenReturn(false);

        mockMvc.perform(
                        get("/api/medical/doctor/appeal/full-info")
                                .param("appealId", "1")
                                .param("doctorId", "1002")
                                .header("Authorization", ACCESS_TOKEN)
                )
                .andExpect(status().isUnauthorized());

        verify(jwtProvider, times(1)).getTokenFromRequest(ACCESS_TOKEN);
        verify(jwtProvider, times(1)).validateAccessToken("invalid_token");

    }

    // доктор не существует
    @Test
    void getAppealFullInfo_doctorNotFound() throws Exception {
        setupValidJwt();

        mockMvc.perform(
                        get("/api/medical/doctor/appeal/full-info")
                                .param("appealId", "1")
                                .param("doctorId", "999999")
                                .header("Authorization", ACCESS_TOKEN)
                )
                .andExpect(status().isNotFound());
        verifyNoInteractions(structureFeignClient);
        verifyNoInteractions(personFeignClient);

    }

    // авторизованный пользователь не является переданным доктором
    @Test
    void getAppealFullInfo_doctorMismatch() throws Exception {

        long doctorId = 1002L;
        long appealId = 1L;
        long patientId = 2001L;

        UUID userUuid = UUID.fromString("123e4567-e89b-12d3-a456-426614175000");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userUuid);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT"), new Role("DOCTOR"), new Role("DIRECTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(get("/api/medical/doctor/appeal/full-info")
                        .param("appealId", String.valueOf(appealId))
                        .param("doctorId", String.valueOf(doctorId))
                        .param("patientId", String.valueOf(patientId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", ACCESS_TOKEN)
                )
                .andExpect(status().isForbidden());
    }

    // доктор и пациент из обращения не из одной организации
    @Test
    void getAppealFullInfo_differentMedicalOrganizations() throws Exception {
        setupValidJwt();
        mockMvc.perform(
                        get("/api/medical/doctor/appeal/full-info")
                                .param("appealId", "3")  // обращение с пациентом из организации 200
                                .param("doctorId", TEST_DOCTOR_ID.toString())  // доктор из организации 100
                                .header("Authorization", ACCESS_TOKEN)
                )
                .andExpect(status().isForbidden());
    }
}
