package academy.kata.mis.medicalservice.controller.outer.patient.patient_department_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.feign.GetDepartmentNamesByIds;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.hamcrest.core.Is;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD,
        value = "/scripts/controller/outer/patient/patient_department_controller/GetDepartments.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD, value = "/scripts/clear.sql")
public class GetDepartmentsIT extends ContextIT {

    private final String accessToken = "Bearer token";

    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private StructureFeignClient structureFeignClient;


    @Test
    void getDepartments_success() throws Exception {
        Long patientId = 10L;
        UUID userId = UUID.fromString("6829e2d3-0fd9-4005-9215-6a94a44cdcaa");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setAuthenticated(true);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT")));

        Map<Long, String> departmentNames = Map.of(
                1L, "Терапия",
                2L, "Хирургия"
        );

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);


        when(structureFeignClient.getDepartmentNamesByIds(anySet()))
                .thenReturn(new GetDepartmentNamesByIds(departmentNames));

        mockMvc.perform(
                        get("/api/medical/patient/department/by/{patientId}", patientId)
                                .header("Authorization", accessToken)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.departments.length()", Is.is(2)))
                .andExpect(jsonPath("$.departments[0].id").exists())
                .andExpect(jsonPath("$.departments[0].name").exists())
                .andExpect(jsonPath("$.departments[1].id").exists())
                .andExpect(jsonPath("$.departments[1].name").exists());

        verify(structureFeignClient, times(1)).getDepartmentNamesByIds(anySet());
    }

    @Test
    void getDepartments_AuthorizationFail() throws Exception {


        Long patientId = 11L;
        UUID anotherUserId = UUID.fromString("00000000-0000-0000-0000-000000000999");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(anotherUserId);
        jwtInfoToken.setAuthenticated(true);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT")));

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        get("/api/medical/patient/department/by/{patientId}", patientId)
                                .header("Authorization", accessToken)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andDo(print())
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(structureFeignClient);
    }

    @Test
    void getDepartments_PatientFail() throws Exception {
        Long patientId = 100L;
        UUID anotherUserId = UUID.randomUUID();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(anotherUserId);
        jwtInfoToken.setAuthenticated(true);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT")));

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);


        mockMvc.perform(
                        get("/api/medical/patient/department/by/{patientId}", patientId)
                                .header("Authorization", accessToken)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isNotFound());
        verifyNoInteractions(structureFeignClient);
    }

}
