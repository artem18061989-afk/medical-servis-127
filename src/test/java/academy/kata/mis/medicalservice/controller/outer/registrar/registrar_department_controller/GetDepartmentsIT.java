package academy.kata.mis.medicalservice.controller.outer.registrar.registrar_department_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.feign.GetDepartmentNamesByIds;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.util.JwtProvider;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.hamcrest.core.Is;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
        mockAuthenticationToken("63fcae3f-ae3c-48e8-b073-b91a2af624b5", true, "REGISTRAR");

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
        mockAuthenticationToken(null, false);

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
        mockAuthenticationToken(UUID.randomUUID().toString(), true, "PATIENT");

        mockMvc.perform(
                        get(URL)
                                .param("registrarId", String.valueOf(1001L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", "Bearer token")
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void getDepartments_NotWorkFail() throws Exception {
        mockAuthenticationToken("0e8e16b9-a474-41f6-9d78-0fe41e6aa564", true, "REGISTRAR");

        List<GetEmployeeStatusDto> employeeStatuses = List.of(
                new GetEmployeeStatusDto(1002L, "FIRED")
        );

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(anySet())).thenReturn(employeeStatuses);

        mockMvc.perform(
                        get(URL)
                                .param("registrarId", String.valueOf(1002L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isForbidden())
                .andExpect(content().string("Registrar was fired!"));

        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeIds(anySet());
    }


    @Test
    void getDepartments_NotAllowedFail() throws Exception {
        mockAuthenticationToken("63fcae3f-ae3c-48e8-b073-b91a2af624b5", true, "REGISTRAR");

        List<GetEmployeeStatusDto> employeeStatuses = List.of(
                new GetEmployeeStatusDto(1001L, "WORK")
        );

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(anySet())).thenReturn(employeeStatuses);

        mockMvc.perform(
                        get(URL)
                                .param("registrarId", String.valueOf(1002L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access not allowed!"));

        verifyNoInteractions(structureFeignClient);
    }


    @Test
    void getDepartments_RegistrarNotFoundFail() throws Exception {
        mockAuthenticationToken("63fcae3f-ae3c-48e8-b073-b91a2af624b5", true, "REGISTRAR");

        List<GetEmployeeStatusDto> employeeStatuses = List.of(
                new GetEmployeeStatusDto(1001L, "WORK")
        );

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(anySet())).thenReturn(employeeStatuses);

        mockMvc.perform(
                        get(URL)
                                .param("registrarId", String.valueOf(2002L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isNotFound())
                .andExpect(content().string("Registrar not found!"));

        verifyNoInteractions(structureFeignClient);
    }

    void mockAuthenticationToken(String id, boolean authenticated, String... roles)
            throws JsonProcessingException {
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        if (!authenticated) {
            jwtInfoToken.setAuthenticated(false);

            when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
            when(jwtProvider.validateAccessToken("token")).thenReturn(false);
            return;
        }

        jwtInfoToken.setUserId(UUID.fromString(id));
        jwtInfoToken.setRoles(Arrays.stream(roles)
                .map(Role::new)
                .collect(Collectors.toSet()));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);
    }

}