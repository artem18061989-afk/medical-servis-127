package academy.kata.mis.medicalservice.controller.outer.doctor.doctor_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.dto.feign.GetDepartmentNamesByIds;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.dto.feign.GetPositionByEmployeeIds;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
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

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, value = "/scripts/controller/outer/doctor/doctor_controller/GetCurrentUserDoctors.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD, value = "/scripts/clear.sql")
class GetCurrentUserDoctorsIT extends ContextIT {

    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private StructureFeignClient structureFeignClient;

    @MockBean
    private PersonFeignClient personFeignClient;

    private final String accessToken = "Bearer token";

    @Test
    void getCurrentDoctorInformation_success() throws Exception {
        UUID userId = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT"), new Role("DOCTOR"), new Role("DIRECTOR")));
        jwtInfoToken.setAuthenticated(true);

        List<GetEmployeeStatusDto> employeeStatuses = List.of(
                new GetEmployeeStatusDto(1002L, "WORK"),
                new GetEmployeeStatusDto(1003L, "WORK"),
                new GetEmployeeStatusDto(1004L, "WORK"),
                new GetEmployeeStatusDto(1005L, "WORK")
        );

        Map<Long, String> departmentNames = Map.of(
                10L, "Department 10",
                11L, "Department 11",
                12L, "Department 12"
        );

        List<GetPositionByEmployeeIds> positions = List.of(
                new GetPositionByEmployeeIds(1002L, PositionShortDto.builder().id(1L).name("Doctor").build()),
                new GetPositionByEmployeeIds(1003L, PositionShortDto.builder().id(1L).name("Doctor").build()),
                new GetPositionByEmployeeIds(1004L, PositionShortDto.builder().id(2L).name("Surgeon").build()),
                new GetPositionByEmployeeIds(1005L, PositionShortDto.builder().id(3L).name("Therapist").build())
        );

        PersonShortDto mockPerson = PersonShortDto.builder()
                .personId(2002L)
                .firstName("John")
                .lastName("Doe")
                .build();

        OrganizationDto organization1Dto = OrganizationDto.builder()
                .id(1L)
                .name("Organization 1")
                .address("Organization 1 address")
                .build();
        OrganizationDto organization2Dto = OrganizationDto.builder()
                .id(2L)
                .name("Organization 2")
                .address("Organization 2 address")
                .build();

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(anySet())).thenReturn(employeeStatuses);
        when(structureFeignClient.getOrganizationById(1L)).thenReturn(organization1Dto);
        when(structureFeignClient.getOrganizationById(2L)).thenReturn(organization2Dto);
        when(structureFeignClient.getDepartmentNamesByIds(anySet())).thenReturn(new GetDepartmentNamesByIds(departmentNames));
        when(structureFeignClient.getDoctorsPositionsByEmployeeId(anySet())).thenReturn(positions);
        when(personFeignClient.getPersonShortDto(anyLong())).thenReturn(mockPerson);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        get("/api/medical/doctor/by/user")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizations.length()", Is.is(2)))
                .andExpect(jsonPath("$.organizations[0].organization.id", Is.is(1)))
                .andExpect(jsonPath("$.organizations[0].organization.name", Is.is("Organization 1")))
                .andExpect(jsonPath("$.organizations[0].departments.length()", Is.is(2)))
                .andExpect(jsonPath("$.organizations[0].departments[0].department.id", Is.is(10)))
                .andExpect(jsonPath("$.organizations[0].departments[0].department.name", Is.is("Department 10")))
                .andExpect(jsonPath("$.organizations[0].departments[0].doctors.length()", Is.is(2)))
                .andExpect(jsonPath("$.organizations[0].departments[0].doctors[0].doctorId", Is.is(1002)))
                .andExpect(jsonPath("$.organizations[0].departments[0].doctors[0].position.name", Is.is("Doctor")))
                .andExpect(jsonPath("$.organizations[1].organization.id", Is.is(2)))
                .andExpect(jsonPath("$.organizations[1].organization.name", Is.is("Organization 2")))
                .andExpect(jsonPath("$.organizations[1].departments.length()", Is.is(1)))
                .andExpect(jsonPath("$.organizations[1].departments[0].department.id", Is.is(12)))
                .andExpect(jsonPath("$.organizations[1].departments[0].department.name", Is.is("Department 12")))
                .andExpect(jsonPath("$.organizations[1].departments[0].doctors.length()", Is.is(1)))
                .andExpect(jsonPath("$.organizations[1].departments[0].doctors[0].doctorId", Is.is(1005)))
                .andExpect(jsonPath("$.organizations[1].departments[0].doctors[0].position.name", Is.is("Therapist")));

        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeIds(anySet());
        verify(structureFeignClient, times(1)).getDepartmentNamesByIds(anySet());
        verify(structureFeignClient, times(1)).getDoctorsPositionsByEmployeeId(anySet());
        verify(personFeignClient, times(4)).getPersonShortDto(anyLong());
    }

    @Test
    void getCurrentDoctorInformation_AuthorizationFail() throws Exception {

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setAuthenticated(false);
        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(false);

        mockMvc.perform(
                        get("/api/medical/doctor")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", "Bearer token")
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(structureFeignClient);
    }
}