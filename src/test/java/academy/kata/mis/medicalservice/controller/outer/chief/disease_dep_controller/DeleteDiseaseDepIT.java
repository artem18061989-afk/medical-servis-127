package academy.kata.mis.medicalservice.controller.outer.chief.disease_dep_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.feign.DepartmentChiefAndIoChiefDTO;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.jdbc.Sql;

import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Sql(
        scripts = "classpath:scripts/controller/outer/chief/disease_dep_controller/DeleteDiseaseDep.sql",
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS
)
@Sql(
        scripts = "classpath:scripts/clear.sql",
        executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS
)
class DeleteDiseaseDepIT extends ContextIT {

    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private StructureFeignClient structureFeignClient;

    private final String accessToken = "Bearer token";

    private void mockStructure(long doctorId, EmployeeStatus status, long departmentId, boolean isChief) {
        GetEmployeeStatusDto dto = new GetEmployeeStatusDto(doctorId, status.name());
        when(structureFeignClient.getEmployeeStatusByEmployeeId(doctorId))
                .thenReturn(dto);

        if (isChief) {
            when(structureFeignClient.getChiefs(departmentId))
                    .thenReturn(new DepartmentChiefAndIoChiefDTO(departmentId, doctorId, null));
        } else {
            when(structureFeignClient.getChiefs(departmentId))
                    .thenReturn(new DepartmentChiefAndIoChiefDTO(departmentId, 9999L, null));
        }
    }

    private JwtAuthentication buildJwt(UUID userUuid) {
        JwtAuthentication jwt = new JwtAuthentication();
        jwt.setUserId(userUuid);
        jwt.setRoles(Set.of(new Role("CHIEF_DOCTOR")));
        jwt.setAuthenticated(true);
        return jwt;
    }

    @Test
    void shouldDeleteDiseaseDepSuccessfully() throws Exception {
        UUID userUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(buildJwt(userUuid));

        mockStructure(1L, EmployeeStatus.WORK, 5L, true);

        mockMvc.perform(delete("/api/medical/chief/disease/dep/delete/{doctorId}/{diseaseDepId}", 1, 200)
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diseaseDep.diseaseDepId").value(200))
                .andExpect(jsonPath("$.diseaseDep.diseaseId").value(100))
                .andExpect(jsonPath("$.diseaseDep.usableStatus").value("DISABLE"));
    }

    @Test
    void shouldFailWhenDoctorNotFound() throws Exception {
        UUID userUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(buildJwt(userUuid));

        mockStructure(9999L, EmployeeStatus.WORK, 5L, true);

        mockMvc.perform(delete("/api/medical/chief/disease/dep/delete/{doctorId}/{diseaseDepId}", 9999, 200)
                        .header("Authorization", accessToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFailWhenDoctorStatusNotWork() throws Exception {
        UUID userUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(buildJwt(userUuid));

        mockStructure(1L, EmployeeStatus.FIRED, 5L, true);

        mockMvc.perform(delete("/api/medical/chief/disease/dep/delete/{doctorId}/{diseaseDepId}", 1, 200)
                        .header("Authorization", accessToken))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Сотрудник не является действующим")));
    }

    @Test
    void shouldFailWhenDoctorIdNotMatchPrincipal() throws Exception {
        UUID anotherUserUuid = UUID.fromString("11111111-1111-1111-1111-111111111111");
        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(buildJwt(anotherUserUuid));

        mockStructure(1L, EmployeeStatus.WORK, 5L, true);

        mockMvc.perform(delete("/api/medical/chief/disease/dep/delete/{doctorId}/{diseaseDepId}", 1, 200)
                        .header("Authorization", accessToken))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Доктор не совпадает")));
    }

    @Test
    void shouldFailWhenDoctorIsNotChiefOfDepartment() throws Exception {
        UUID userUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(buildJwt(userUuid));

        mockStructure(1L, EmployeeStatus.WORK, 5L, false);

        mockMvc.perform(delete("/api/medical/chief/disease/dep/delete/{doctorId}/{diseaseDepId}", 1, 200)
                        .header("Authorization", accessToken))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("не является заведующим")));
    }

    @Test
    void shouldFailWhenDiseaseDepNotFound() throws Exception {
        UUID userUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(buildJwt(userUuid));

        mockStructure(1L, EmployeeStatus.WORK, 5L, true);

        mockMvc.perform(delete("/api/medical/chief/disease/dep/delete/{doctorId}/{diseaseDepId}", 1, 9999)
                        .header("Authorization", accessToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFailWhenDiseaseDepAlreadyDisabled() throws Exception {
        UUID userUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(buildJwt(userUuid));

        mockStructure(1L, EmployeeStatus.WORK, 5L, true);

        mockMvc.perform(delete("/api/medical/chief/disease/dep/delete/{doctorId}/{diseaseDepId}", 1, 202)
                        .header("Authorization", accessToken))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("уже отключено")));
    }

    @Test
    void shouldFailWhenDiseaseHasAnyAppeals() throws Exception {
        UUID userUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(buildJwt(userUuid));

        mockStructure(1L, EmployeeStatus.WORK, 5L, true);

        mockMvc.perform(delete("/api/medical/chief/disease/dep/delete/{doctorId}/{diseaseDepId}", 1, 201)
                        .header("Authorization", accessToken))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("есть обращения")));
    }
}
