package academy.kata.mis.medicalservice.controller.outer.registrar.registrar_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.enums.Gender;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.hamcrest.core.Is;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD,
        value = "classpath:scripts/controller/outer/registrar/registrar_controller/GetCurrentUserRegistrars.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD,
        value = "/scripts/clear.sql")
@SpringBootTest
@ContextConfiguration
@AutoConfigureMockMvc
public class GetCurrentUserRegistrarsIT extends ContextIT {

    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private StructureFeignClient structureFeignClient;

    @MockBean
    private PersonFeignClient personFeignClient;

    private static final String ACCESS_TOKEN = "Bearer token";
    private static final String TOKEN = "token";
    private static final UUID USER_ID = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
    private static final String API_ENDPOINT = "/api/medical/registrar/by/user";

    private OrganizationDto organization1;
    private OrganizationDto organization2;
    private PersonShortDto person2002;
    private PersonShortDto person2003;
    private JwtAuthentication jwtAuthentication;

    @BeforeEach
    void setUp() throws Exception {
        initializeTestData();
        configureJwtMocks();
    }

    private void initializeTestData() {
        organization1 = OrganizationDto.builder()
                .id(10L)
                .name("organization1")
                .address("ул. Ленина 1")
                .build();

        organization2 = OrganizationDto.builder()
                .id(11L)
                .name("organization2")
                .address("пр. Победы 2")
                .build();

        person2002 = PersonShortDto.builder()
                .personId(2002L)
                .firstName("FirstName2002")
                .lastName("LastName2002")
                .patronymic("Patronymic2002")
                .gender(Gender.FEMALE)
                .birthday(LocalDate.of(1990, 1, 1))
                .build();

        person2003 = PersonShortDto.builder()
                .personId(2003L)
                .firstName("FirstName2003")
                .lastName("LastName2003")
                .patronymic("Patronymic2003")
                .gender(Gender.MALE)
                .birthday(LocalDate.of(1985, 5, 20))
                .build();

        jwtAuthentication = new JwtAuthentication();
        jwtAuthentication.setUserId(USER_ID);
        jwtAuthentication.setRoles(Set.of(new Role("REGISTRAR")));
        jwtAuthentication.setAuthenticated(true);
    }

    private void configureJwtMocks() throws Exception {
        when(jwtProvider.getTokenFromRequest(ACCESS_TOKEN)).thenReturn(TOKEN);
        when(jwtProvider.validateAccessToken(TOKEN)).thenReturn(true);
        when(jwtProvider.getAuthentication(TOKEN)).thenReturn(jwtAuthentication);
    }

    private void configureStructureFeignMocks(List<GetEmployeeStatusDto> statuses) {
        when(structureFeignClient.getEmployeeStatusByEmployeeIds(anySet())).thenReturn(statuses);
        when(structureFeignClient.getOrganizationById(10L)).thenReturn(organization1);
        when(structureFeignClient.getOrganizationById(11L)).thenReturn(organization2);
    }

    private void configurePersonFeignMocks() {
        when(personFeignClient.getPersonShortDto(2002L)).thenReturn(person2002);
        when(personFeignClient.getPersonShortDto(2003L)).thenReturn(person2003);
    }

    private ResultActions executeGetCurrentUserRegistrarsRequest() throws Exception {
        return mockMvc.perform(get(API_ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", ACCESS_TOKEN));
    }

    @Test
    void shouldReturnAllRegistrarsWhenAllEmployeesHaveWorkStatus() throws Exception {
        List<GetEmployeeStatusDto> statuses = List.of(
                new GetEmployeeStatusDto(1002L, "WORK"),
                new GetEmployeeStatusDto(1003L, "WORK")
        );

        configureStructureFeignMocks(statuses);
        configurePersonFeignMocks();
        executeGetCurrentUserRegistrarsRequest()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizations.length()", Is.is(2)))
                .andExpect(jsonPath("$.organizations[0].organization.id", Is.is(10)))
                .andExpect(jsonPath("$.organizations[0].organization.name", Is.is("organization1")))
                .andExpect(jsonPath("$.organizations[0].registrars.length()", Is.is(1)))
                .andExpect(jsonPath("$.organizations[0].registrars[0].registrarId", Is.is(1002)))
                .andExpect(jsonPath("$.organizations[0].registrars[0].person.firstName", Is.is("FirstName2002")))
                .andExpect(jsonPath("$.organizations[1].organization.id", Is.is(11)))
                .andExpect(jsonPath("$.organizations[1].organization.name", Is.is("organization2")))
                .andExpect(jsonPath("$.organizations[1].registrars.length()", Is.is(1)))
                .andExpect(jsonPath("$.organizations[1].registrars[0].registrarId", Is.is(1003)))
                .andExpect(jsonPath("$.organizations[1].registrars[0].person.firstName", Is.is("FirstName2003")))
                .andDo(print());
        verifyFeignClientInteractions(2, 2, 2);
    }

    @Test
    void shouldReturnForbiddenWhenAuthorizationHeaderIsMissing() throws Exception {
        mockMvc.perform(get(API_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnOnlyRegistrarsWithWorkStatus() throws Exception {
        List<GetEmployeeStatusDto> statuses = List.of(
                new GetEmployeeStatusDto(1002L, "DISMISSED"),
                new GetEmployeeStatusDto(1003L, "WORK")
        );

        configureStructureFeignMocks(statuses);
        configurePersonFeignMocks();

        executeGetCurrentUserRegistrarsRequest()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organizations.length()", Is.is(1)))
                .andExpect(jsonPath("$.organizations[0].organization.id", Is.is(11)))
                .andExpect(jsonPath("$.organizations[0].organization.name", Is.is("organization2")))
                .andExpect(jsonPath("$.organizations[0].registrars[0].registrarId", Is.is(1003)))
                .andExpect(jsonPath("$.organizations[0].registrars[0].person.firstName", Is.is("FirstName2003")))
                .andDo(print());
        verifyFeignClientInteractions(1, 1, 1);
    }

    @Test
    void shouldReturnEmptyListWhenNoRegistrarsHaveWorkStatus() throws Exception {
        List<GetEmployeeStatusDto> statuses = List.of(
                new GetEmployeeStatusDto(1002L, "DISMISSED"),
                new GetEmployeeStatusDto(1003L, "DISMISSED")
        );

        configureStructureFeignMocks(statuses);
        configurePersonFeignMocks();
        executeGetCurrentUserRegistrarsRequest()
                .andExpect(status().isOk())
                .andExpect(content().json("{\"organizations\":[]}"))
                .andDo(print());

        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeIds(anySet());
        verifyNoInteractions(personFeignClient);
    }

    private void verifyFeignClientInteractions(int structureOrgCalls, int personCalls, int expectedPersonCallsCount) {
        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeIds(anySet());
        verify(structureFeignClient, times(structureOrgCalls)).getOrganizationById(anyLong());
        verify(personFeignClient, times(personCalls)).getPersonShortDto(anyLong());
    }
}