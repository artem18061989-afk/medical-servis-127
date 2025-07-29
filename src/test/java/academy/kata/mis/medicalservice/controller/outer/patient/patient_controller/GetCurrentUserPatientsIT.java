package academy.kata.mis.medicalservice.controller.outer.patient.patient_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.hamcrest.core.Is;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;



@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, value = "/scripts/controller/outer/patient/patient_controller/GetCurrentUserPatients.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD, value = "/scripts/clear.sql")
class GetCurrentUserPatientsIT extends ContextIT {

    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private StructureFeignClient structureFeignClient;

    @MockBean
    private PersonFeignClient personFeignClient;

    private final String accessToken = "Bearer token";

    @Test
    void getCurrentPatientsInformation_success() throws Exception {
        UUID userId = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT")));
        jwtInfoToken.setAuthenticated(true);

        List<OrganizationDto> organizations = List.of(
                OrganizationDto.builder().id(1L).name("Organization 1").address("Address 1").build(),
                OrganizationDto.builder().id(2L).name("Organization 2").address("Address 2").build(),
                OrganizationDto.builder().id(3L).name("Organization 3").address("Address 3").build()
        );

        List<PersonShortDto> personShortDtos = List.of(
                PersonShortDto.builder().personId(101L).firstName("John").lastName("Doe").build(),
                PersonShortDto.builder().personId(102L).firstName("Jane").lastName("Smith").build(),
                PersonShortDto.builder().personId(103L).firstName("Alice").lastName("Johnson").build()
        );

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        when(structureFeignClient.getOrganizationsByIds(Set.of(1L, 2L, 3L)))
                .thenReturn(organizations);

        when(personFeignClient.getPersonShortDtos(Set.of(101L, 102L, 103L)))
                .thenReturn(personShortDtos);

        mockMvc.perform(
                        get("/api/medical/patient/by/user")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patients.length()", Is.is(3)))
                .andExpect(jsonPath("$.patients[0].organization.id", Is.is(1)))
                .andExpect(jsonPath("$.patients[0].organization.name", Is.is("Organization 1")))
                .andExpect(jsonPath("$.patients[0].patient.person.firstName", Is.is("John")))
                .andExpect(jsonPath("$.patients[1].organization.id", Is.is(2)))
                .andExpect(jsonPath("$.patients[1].organization.name", Is.is("Organization 2")))
                .andExpect(jsonPath("$.patients[1].patient.person.firstName", Is.is("Jane")))
                .andExpect(jsonPath("$.patients[2].organization.id", Is.is(3)))
                .andExpect(jsonPath("$.patients[2].organization.name", Is.is("Organization 3")))
                .andExpect(jsonPath("$.patients[2].patient.person.firstName", Is.is("Alice")));

        verify(structureFeignClient, times(1))
                .getOrganizationsByIds(Set.of(1L, 2L, 3L));

        verify(personFeignClient, times(1))
                .getPersonShortDtos(Set.of(101L, 102L, 103L));
    }

    @Test
    void getCurrentPatientsInformation_userIsNotPatient() throws Exception {
        UUID userId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000"); // пользователь без пациентов

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        get("/api/medical/patient/by/user")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patients").isArray())
                .andExpect(jsonPath("$.patients.length()", Is.is(0)));

        verifyNoInteractions(structureFeignClient);
        verifyNoInteractions(personFeignClient);
    }

    @Test
    void getCurrentPatientInformation_AuthorizationFail() throws Exception {

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setAuthenticated(false);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(false);

        mockMvc.perform(
                        get("/api/medical/patient/by/user")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(structureFeignClient);
        verifyNoInteractions(personFeignClient);
    }
}