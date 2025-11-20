package academy.kata.mis.medicalservice.controller.outer.chief.disease_dep_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;

import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Sql(
        scripts = "classpath:scripts/controller/outer/chief/disease_dep_controller/CreateOrUpdateDiseaseDep.sql",
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS
)
@Sql(
        scripts = "classpath:scripts/clear.sql",
        executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS
)
class CreateOrUpdateDiseaseDepIT extends ContextIT {

    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private StructureFeignClient structureFeignClient;

    private final String accessToken = "Bearer token";

    private void mockStructure(long doctorId, EmployeeStatus status) {
        GetEmployeeStatusDto dto = new GetEmployeeStatusDto(doctorId, status.name());
        when(structureFeignClient.getEmployeeStatusByEmployeeId(doctorId))
                .thenReturn(dto);
    }

    private void mockIsChiefOrIoChief(long employeeId, long departmentId, boolean result) {
        when(structureFeignClient.isChiefOrIoChief(employeeId, departmentId)).thenReturn(result);
    }

    private String buildRequestJson(long doctorId, long diseaseId, String usableStatus) {
        return """
                {
                  "doctorId": %d,
                  "diseaseId": %d,
                  "usableStatus": "%s"
                }
                """.formatted(doctorId, diseaseId, usableStatus);
    }

    @Test
    void shouldCreateDiseaseDepWithEnable() throws Exception {
        UUID userUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        JwtAuthentication jwt = new JwtAuthentication();
        jwt.setUserId(userUuid);
        jwt.setRoles(Set.of(new Role("CHIEF_DOCTOR")));
        jwt.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwt);

        when(structureFeignClient.getEmployeeStatusByEmployeeId(1L))
                .thenReturn(new GetEmployeeStatusDto(1L, "WORK"));
        when(structureFeignClient.isChiefOrIoChief(1L, 5L)).thenReturn(true);
        mockMvc.perform(post("/api/medical/chief/disease/dep/create-or-update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestJson(1L, 10L, "ENABLE"))
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diseaseDep.diseaseId").value(10))
                .andExpect(jsonPath("$.diseaseDep.usableStatus").value("ENABLE"));
    }

    @Test
    void shouldFailWhenDiseaseIsDisabled() throws Exception {
        UUID userUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        JwtAuthentication jwt = new JwtAuthentication();
        jwt.setUserId(userUuid);
        jwt.setRoles(Set.of(new Role("CHIEF_DOCTOR")));
        jwt.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwt);

        when(structureFeignClient.getEmployeeStatusByEmployeeId(1L))
                .thenReturn(new GetEmployeeStatusDto(1L, "WORK"));
        when(structureFeignClient.isChiefOrIoChief(1L, 5L)).thenReturn(true);
        mockMvc.perform(post("/api/medical/chief/disease/dep/create-or-update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestJson(1L, 99L, "ENABLE"))
                        .header("Authorization", accessToken))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("недоступ")));
    }

    @Test
    void shouldFailWhenDoctorNotFound() throws Exception {
        UUID userUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        JwtAuthentication jwt = new JwtAuthentication();
        jwt.setUserId(userUuid);
        jwt.setRoles(Set.of(new Role("CHIEF_DOCTOR")));
        jwt.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwt);

        mockMvc.perform(post("/api/medical/chief/disease/dep/create-or-update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestJson(9999L, 10L, "ENABLE"))
                        .header("Authorization", accessToken))
                .andExpect(status().isNotFound());
    }


    @Test
    void shouldFailWhenDiseaseNotFound() throws Exception {
        UUID userUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        JwtAuthentication jwt = new JwtAuthentication();
        jwt.setUserId(userUuid);
        jwt.setRoles(Set.of(new Role("CHIEF_DOCTOR")));
        jwt.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwt);

        when(structureFeignClient.getEmployeeStatusByEmployeeId(1L))
                .thenReturn(new GetEmployeeStatusDto(1L, "WORK"));
        when(structureFeignClient.isChiefOrIoChief(1L, 5L)).thenReturn(true);
        mockMvc.perform(post("/api/medical/chief/disease/dep/create-or-update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestJson(1L, 9999L, "ENABLE"))
                        .header("Authorization", accessToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateDiseaseDepStatus() throws Exception {
        UUID userUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        JwtAuthentication jwt = new JwtAuthentication();
        jwt.setUserId(userUuid);
        jwt.setRoles(Set.of(new Role("CHIEF_DOCTOR")));
        jwt.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwt);

        when(structureFeignClient.getEmployeeStatusByEmployeeId(1L))
                .thenReturn(new GetEmployeeStatusDto(1L, "WORK"));
        when(structureFeignClient.isChiefOrIoChief(1L, 5L)).thenReturn(true);
        mockMvc.perform(post("/api/medical/chief/disease/dep/create-or-update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestJson(1L, 407L, "DISABLE"))
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diseaseDep.usableStatus").value("DISABLE"));
    }

    @Test
    void shouldFailWhenDoctorIdNotMatchPrincipal() throws Exception {
        UUID anotherUserUuid = UUID.fromString("11111111-1111-1111-1111-111111111111");
        JwtAuthentication jwt = new JwtAuthentication();
        jwt.setUserId(anotherUserUuid);
        jwt.setRoles(Set.of(new Role("CHIEF_DOCTOR")));
        jwt.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwt);

        // статус сотрудника = WORK
        mockStructure(1L, EmployeeStatus.WORK);
        // роль заведующего/ИО подтверждаем булеаном
        when(structureFeignClient.isChiefOrIoChief(1L, 4L)).thenReturn(true);

        mockMvc.perform(post("/api/medical/chief/disease/dep/create-or-update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestJson(1L, 10L, "ENABLE"))
                        .header("Authorization", accessToken))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Доктор не совпадает")));
    }

    @Test
    void shouldFailWhenDoctorStatusNotWork() throws Exception {
        UUID userUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        JwtAuthentication jwt = new JwtAuthentication();
        jwt.setUserId(userUuid);
        jwt.setRoles(Set.of(new Role("CHIEF_DOCTOR")));
        jwt.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwt);

        when(structureFeignClient.getEmployeeStatusByEmployeeId(1L))
                .thenReturn(new GetEmployeeStatusDto(1L, "FIRED"));
        when(structureFeignClient.isChiefOrIoChief(1L, 5L)).thenReturn(true);
        mockMvc.perform(post("/api/medical/chief/disease/dep/create-or-update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestJson(1L, 10L, "ENABLE"))
                        .header("Authorization", accessToken))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("не является действующим")));
    }
}
