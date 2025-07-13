package academy.kata.mis.medicalservice.controller.outer.registrar.registrar_department_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.feign.GetDepartmentNamesByIds;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.hamcrest.core.Is;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD,
        value = "/scripts/controller/outer/registrar/registrar_department_controller/GetDepartments.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD, value = "/scripts/clear.sql")
class GetDepartmentsIT extends ContextIT {

    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private StructureFeignClient structureFeignClient;

    private static final String URL = "/api/medical/registrar/department/all/departments";

    private final String accessToken = "Bearer token";

    @Test
    void getDepartments_success() throws Exception {
        UUID userId = UUID.fromString("63fcae3f-ae3c-48e8-b073-b91a2af624b5");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("REGISTRAR")));
        jwtInfoToken.setAuthenticated(true);

        List<GetEmployeeStatusDto> employeeStatuses = List.of(
                new GetEmployeeStatusDto(1001L, "WORK")
        );

        GetDepartmentNamesByIds departmentNamesByIds = new GetDepartmentNamesByIds(Map.of(
                10L, "Department 10",
                11L, "Department 11"));


        OrganizationDto organizationDto = OrganizationDto.builder()
                .id(1L)
                .name("OrganizationName")
                .address("OrganizationAddress")
                .build();

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(anySet())).thenReturn(employeeStatuses);
        when(structureFeignClient.getDepartmentNamesByIds(anySet())).thenReturn(departmentNamesByIds);
        when(structureFeignClient.getOrganizationById(anyLong())).thenReturn(organizationDto);

        mockMvc.perform(
                        get(URL)
                                .param("registrarId", String.valueOf(1001L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.departments.length()", Is.is(2)))
                .andExpect(jsonPath("$.departments[0].id", Is.is(10)))
                .andExpect(jsonPath("$.departments[0].name", Is.is("Department 10")))
                .andExpect(jsonPath("$.departments[1].id", Is.is(11)))
                .andExpect(jsonPath("$.departments[1].name", Is.is("Department 11")));

        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeIds(anySet());
        verify(structureFeignClient, times(1)).getDepartmentNamesByIds(anySet());
        verify(structureFeignClient, times(1)).getOrganizationById(anyLong());
    }

    @Test
    void getDepartments_AuthorizationFail() throws Exception {
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setAuthenticated(false);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(false);

        mockMvc.perform(
                        get(URL)
                                .param("registrarId", anyString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", "Bearer token")
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(structureFeignClient);
    }

    @Test
    void getDepartments_AuthentificationFail() throws Exception {
        UUID userId = UUID.randomUUID();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT")));
        jwtInfoToken.setAuthenticated(true);

        mockMvc.perform(
                        get(URL)
                                .param("registrarId", anyString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", "Bearer token")
                )
                .andExpect(status().is4xxClientError());
    }

    @Test
    void getDepartments_NotWorkFail() throws Exception {
        UUID userId = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("REGISTRAR")));
        jwtInfoToken.setAuthenticated(true);

        List<GetEmployeeStatusDto> employeeStatuses = List.of(
                new GetEmployeeStatusDto(1002L, "FIRED")
        );

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(anySet())).thenReturn(employeeStatuses);

        mockMvc.perform(
                        get(URL)
                                .param("registrarId", String.valueOf(1002L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().is4xxClientError());
    }


    @Test
    void getDepartments_NotAllowedFail() throws Exception {
        UUID userId = UUID.fromString("63fcae3f-ae3c-48e8-b073-b91a2af624b5");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("REGISTRAR")));
        jwtInfoToken.setAuthenticated(true);

        List<GetEmployeeStatusDto> employeeStatuses = List.of(
                new GetEmployeeStatusDto(1001L, "WORK")
        );

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(anySet())).thenReturn(employeeStatuses);

        mockMvc.perform(
                        get(URL)
                                .param("registrarId", String.valueOf(1002L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().is4xxClientError());
    }

}