package academy.kata.mis.medicalservice.controller.outer.doctor.doctorDiseaseDep_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, value = "/scripts/controller/outer/doctor/doctorDiseaseDep_controller/GetDiseaseDepByParam.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD, value = "/scripts/clear.sql")
public class GetDiseaseDepByParamIT extends ContextIT {
    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private StructureFeignClient structureFeignClient;

    @MockBean
    private PersonFeignClient personFeignClient;

    private final String accessToken = "Bearer token";

    private JwtAuthentication createJwtAuthentication() {
        String userId = "63fcae3f-ae3c-48e8-b073-b91a2af624b5";
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(UUID.fromString(userId));
        jwtInfoToken.setRoles(Set.of(new Role("CHIEF_DOCTOR"), new Role("DOCTOR"), new Role("DIRECTOR")));
        jwtInfoToken.setAuthenticated(true);
        return jwtInfoToken;
    }

    @Test
    void getDiseaseDepByParamResp_successful_returnCorrectResponse() throws Exception {

        long doctorId = 10001L;
        JwtAuthentication jwtInfoToken = createJwtAuthentication();

        GetEmployeeStatusDto employeeStatusDto = new GetEmployeeStatusDto(
                doctorId, EmployeeStatus.WORK.name()
        );

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(anySet()))
                .thenReturn(Collections.singletonList(employeeStatusDto));

        mockMvc.perform(
                        get("/api/medical/doctor/disease/dep/disease")
                                .param("page", "1")
                                .param("size", "10")
                                .param("doctorId", String.valueOf(doctorId))
                                .param("diseaseName", "name")
                                .param("identifier", "identifier")
                                .param("usableStatus", "ENABLE")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                                .with(authentication(jwtInfoToken))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(5))
                .andExpect(jsonPath("$.diseases.length()").value(5))
                .andExpect(jsonPath("$.diseases[0].name").value("name10"))
                .andExpect(jsonPath("$.diseases[0].identifier").value("identifier10"))
                .andExpect(jsonPath("$.diseases[0].usableStatus").value("ENABLE"));

        mockMvc.perform(
                        get("/api/medical/doctor/disease/dep/disease")
                                .param("page", "1")
                                .param("size", "10")
                                .param("doctorId", String.valueOf(doctorId))
                                .param("diseaseName", "name10")
                                .param("identifier", "identifier10")
                                .param("usableStatus", "ENABLE")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                                .with(authentication(jwtInfoToken))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.diseases.length()").value(1))
                .andExpect(jsonPath("$.diseases[0].name").value("name10"))
                .andExpect(jsonPath("$.diseases[0].identifier").value("identifier10"))
                .andExpect(jsonPath("$.diseases[0].usableStatus").value("ENABLE"));

        mockMvc.perform(
                        get("/api/medical/doctor/disease/dep/disease")
                                .param("page", "1")
                                .param("size", "10")
                                .param("doctorId", String.valueOf(doctorId))
                                .param("order", "NAME_DESC")
                                .param("usableStatus", "ENABLE")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                                .with(authentication(jwtInfoToken))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(5))
                .andExpect(jsonPath("$.diseases.length()").value(5))
                .andExpect(jsonPath("$.diseases[0].name").value("name14"));

        mockMvc.perform(
                        get("/api/medical/doctor/disease/dep/disease")
                                .param("page", "1")
                                .param("size", "10")
                                .param("doctorId", String.valueOf(doctorId))
                                .param("order", "IDENTIFIER_DESC")
                                .param("usableStatus", "ENABLE")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                                .with(authentication(jwtInfoToken))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(5))
                .andExpect(jsonPath("$.diseases.length()").value(5))
                .andExpect(jsonPath("$.diseases[0].identifier").value("identifier14"));
    }

    @Test
    void getDiseaseDepByParam_invalidPage_returnBadRequest() throws Exception {
        long doctorId = 10001L;
        JwtAuthentication jwtInfoToken = createJwtAuthentication();

        GetEmployeeStatusDto employeeStatusDto = new GetEmployeeStatusDto(
                doctorId, EmployeeStatus.WORK.name()
        );

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(anySet()))
                .thenReturn(Collections.singletonList(employeeStatusDto));

        mockMvc.perform(
                        get("/api/medical/doctor/disease/dep/disease")
                                .param("page", "0")
                                .param("size", "10")
                                .param("doctorId", String.valueOf(doctorId))
                                .param("diseaseName", "name")
                                .param("identifier", "identifier")
                                .param("usableStatus", "ENABLE")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                                .with(authentication(jwtInfoToken))
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void getDiseaseDepByParam_invalidSize_returnBadRequest() throws Exception {
        long doctorId = 10001L;
        JwtAuthentication jwtInfoToken = createJwtAuthentication();

        GetEmployeeStatusDto employeeStatusDto = new GetEmployeeStatusDto(
                doctorId, EmployeeStatus.WORK.name()
        );

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(anySet()))
                .thenReturn(Collections.singletonList(employeeStatusDto));

        mockMvc.perform(
                        get("/api/medical/doctor/disease/dep/disease")
                                .param("page", "1")
                                .param("size", "0")
                                .param("doctorId", String.valueOf(doctorId))
                                .param("diseaseName", "name")
                                .param("identifier", "identifier")
                                .param("usableStatus", "ENABLE")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                                .with(authentication(jwtInfoToken))
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void getDiseaseDepByParam_invalidEmployeeStatus_returnForbidden() throws Exception {
        long doctorId = 10001L;
        JwtAuthentication jwtInfoToken = createJwtAuthentication();

        GetEmployeeStatusDto employeeStatusDto = new GetEmployeeStatusDto(
                doctorId, EmployeeStatus.FIRED.name()
        );

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(anySet()))
                .thenReturn(Collections.singletonList(employeeStatusDto));

        mockMvc.perform(
                        get("/api/medical/doctor/disease/dep/disease")
                                .param("page", "1")
                                .param("size", "10")
                                .param("doctorId", String.valueOf(doctorId))
                                .param("diseaseName", "name")
                                .param("identifier", "identifier")
                                .param("usableStatus", "ENABLE")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                                .with(authentication(jwtInfoToken))
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void getDiseaseDepByParam_invalidToken_returnUnauthorized() throws Exception {
        long doctorId = 10001L;
        String userId = "63fcae3f-ae3c-48e8-b073-b91a2af624b5";
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(UUID.fromString(userId));
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(false);



        GetEmployeeStatusDto employeeStatusDto = new GetEmployeeStatusDto(
                doctorId, EmployeeStatus.FIRED.name()
        );

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(anySet()))
                .thenReturn(Collections.singletonList(employeeStatusDto));
        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(false);

        mockMvc.perform(
                        get("/api/medical/doctor/disease/dep/disease")
                                .param("page", "1")
                                .param("size", "10")
                                .param("doctorId", String.valueOf(doctorId))
                                .param("diseaseName", "name")
                                .param("identifier", "identifier")
                                .param("usableStatus", "ENABLE")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                                .with(authentication(jwtInfoToken))
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getDiseaseDepByParam_invalidAuthorize_returnUnauthorized() throws Exception {
        long doctorId = 10002L;
        JwtAuthentication jwtInfoToken = createJwtAuthentication();

        GetEmployeeStatusDto employeeStatusDto = new GetEmployeeStatusDto(
                doctorId, EmployeeStatus.WORK.name()
        );

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(anySet()))
                .thenReturn(Collections.singletonList(employeeStatusDto));

        mockMvc.perform(
                        get("/api/medical/doctor/disease/dep/disease")
                                .param("page", "1")
                                .param("size", "10")
                                .param("doctorId", String.valueOf(doctorId))
                                .param("diseaseName", "name")
                                .param("identifier", "identifier")
                                .param("usableStatus", "ENABLE")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                                .with(authentication(jwtInfoToken))
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getDiseaseDepByParam_invalidDoctorNotFound_returnUnauthorized() throws Exception {
        long doctorId = 123123L;
        String userId = "63fcae3f-ae3c-48e8-b073-b91a2af624b5";
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(UUID.fromString(userId));
        jwtInfoToken.setRoles(Set.of(new Role("CHIEF_DOCTOR"), new Role("DOCTOR"), new Role("DIRECTOR")));
        jwtInfoToken.setAuthenticated(true);

        GetEmployeeStatusDto employeeStatusDto = new GetEmployeeStatusDto(
                doctorId, EmployeeStatus.WORK.name()
        );

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(anySet()))
                .thenReturn(Collections.singletonList(employeeStatusDto));

        mockMvc.perform(
                        get("/api/medical/doctor/disease/dep/disease")
                                .param("page", "1")
                                .param("size", "10")
                                .param("doctorId", String.valueOf(doctorId))
                                .param("diseaseName", "name")
                                .param("identifier", "identifier")
                                .param("usableStatus", "ENABLE")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                                .with(authentication(jwtInfoToken))
                )
                .andExpect(status().isUnauthorized());
    }


}
