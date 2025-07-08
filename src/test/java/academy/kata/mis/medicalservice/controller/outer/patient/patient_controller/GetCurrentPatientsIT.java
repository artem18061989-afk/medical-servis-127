package academy.kata.mis.medicalservice.controller.outer.patient.patient_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD,
        value = "/scripts/controller/outer/patient/patient_controller/GetCurrentPatients.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD, value = "/scripts/clear.sql")
public class GetCurrentPatientsIT extends ContextIT {

    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private PersonFeignClient personFeignClient;

    private final String accessToken = "Bearer token";

    @Test
    void getCurrentPatientInfo_success_withPatientId() throws Exception {

        Long patientId = 10L;
        UUID userId = UUID.fromString("6829e2d3-0fd9-4005-9215-6a94a44cdcaa");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT")));
        jwtInfoToken.setAuthenticated(true);


        PersonShortDto mockPerson = PersonShortDto.builder()
                .personId(patientId)
                .firstName("Alex")
                .lastName("Mee")
                .build();

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        when(personFeignClient.getPersonShortDto(patientId)).thenReturn(mockPerson);

        //выполняем запрос с patientId
        mockMvc.perform(
                        get("/api/medical/patient/current")
                                .param("patientId", patientId.toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.patient.patientId").value(patientId))
                .andExpect(jsonPath("$.patient.person.personId").value(patientId))
                .andExpect(jsonPath("$.patient.person.firstName").value("Alex"))
                .andExpect(jsonPath("$.patient.person.lastName").value("Mee"));


    }

    @Test
    void getCurrentPatientInfo_fail_withInvalidToken() throws Exception {

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setAuthenticated(false);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(false);

        mockMvc.perform(
                get("/api/medical/patient/current")
                        .param("patientId", "10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken)
        ).
                andExpect(status().isUnauthorized());
    }

    @Test
    void getCurrentPatientInfo_fail_unauthorizedAccess() throws Exception {
        Long patientId = 10L;
        UUID userId = UUID.fromString("780e70be-c901-4deb-8baa-9f58ba4a39d2");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                get("/api/medical/patient/current")
                        .param("patientId", patientId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken)
        )
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getCurrentPatientInfo_fail_patientNotFound() throws Exception {
        Long patientId = 100L;
        UUID userId = UUID.fromString("780e0000-0000-0000-0000-9f58ba4a39d2");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        get("/api/medical/patient/current")
                                .param("patientId", patientId.toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andDo(print())
                .andExpect(status().isNotFound());
    }
}
