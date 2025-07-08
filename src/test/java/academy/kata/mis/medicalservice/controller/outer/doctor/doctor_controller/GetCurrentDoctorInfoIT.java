package academy.kata.mis.medicalservice.controller.outer.doctor.doctor_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.entity.building.BuildingShortDto;
import academy.kata.mis.medicalservice.dto.entity.cabinet.CabinetShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.hamcrest.core.Is;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static academy.kata.mis.medicalservice.model.enums.Gender.MALE;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS, value = "/scripts/controller/outer/doctor/doctor_controller/GetCurrentDoctorInfo.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS, value = "/scripts/clear.sql")
class GetCurrentDoctorInfoIT extends ContextIT {

    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private StructureFeignClient structureFeignClient;

    @MockBean
    private PersonFeignClient personFeignClient;

    @Autowired
    private DoctorService  doctorService;

    private final String accessToken = "Bearer token";

    @ParameterizedTest
   @ValueSource(longs = {1001L, 1002L, 1003L, 1004L})
    void getCurrentDoctorInformation_success(long employeeId) throws Exception {
        Doctor doctor = doctorService.findDoctorById(employeeId);
        UUID userId = doctor.getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT"), new Role("DOCTOR"), new Role("DIRECTOR")));
        jwtInfoToken.setAuthenticated(true);

        PersonShortDto mockPerson = PersonShortDto.builder()
                .personId(doctor.getPersonId())
                .firstName("John")
                .lastName("Doe")
                .patronymic("null")
                .gender(MALE)
                .birthday(LocalDate.parse("1000-01-01"))
                .build();

        PositionShortDto mockPosition = PositionShortDto.builder()
                .id(11L)
                .name("position 1")
                .build();

        OrganizationDto mockOrganization = OrganizationDto.builder()
                .id(1L)
                .name("Organization 1")
                .address("Organization 1 address")
                .build();

        BuildingShortDto mockBuilding = BuildingShortDto.builder()
                .id(1111L)
                .address("Building 1 address")
                .build();

        CabinetShortDto mockCabinet = CabinetShortDto.builder()
                .id(11111L)
                .number("1")
                .build();

        GetEmployeeStatusDto mockStatusDto = new GetEmployeeStatusDto(employeeId, EmployeeStatus.WORK.name());

        when(structureFeignClient.getEmployeeStatusByEmployeeId(employeeId)).thenReturn(mockStatusDto);
        when(personFeignClient.getPersonShortDto(doctor.getPersonId())).thenReturn(mockPerson);
        when(structureFeignClient.getDoctorsPositionByEmployeeId(employeeId)).thenReturn(mockPosition);
        when(structureFeignClient.getOrganizationById(doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId()))
                                    .thenReturn(mockOrganization);
        when(structureFeignClient.findCabinetByPositionId(mockPosition.id())).thenReturn(mockCabinet);
        when(structureFeignClient.findBuildingByCabinetId(mockCabinet.id())).thenReturn(mockBuilding);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                get("/api/medical/doctor/by/doctor")
                        .param("doctorId", String.valueOf(employeeId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken)
        )
                .andExpect(status().isOk())
                .andExpect(result -> Assertions.assertEquals(jwtInfoToken.getUserId(), userId))
                .andExpect(result -> Assertions.assertNotNull(doctor))
                .andExpect(rezult -> Assertions.assertEquals(mockStatusDto.status(), EmployeeStatus.WORK.name()))
                .andExpect(jsonPath("$.doctorId", Is.is((int) employeeId)))
                .andExpect(jsonPath("$.person.personId", Is.is((int) doctor.getPersonId())))
                .andExpect(jsonPath("$.person.firstName", Is.is("John")))
                .andExpect(jsonPath("$.person.lastName", Is.is("Doe")))
                .andExpect(jsonPath("$.person.patronymic", Is.is("null")))
                .andExpect(jsonPath("$.person.gender", Is.is("MALE")))
                .andExpect(jsonPath("$.person.birthday", Is.is("1000-01-01")))
                .andExpect(jsonPath("$.position.id", Is.is(11)))
                .andExpect(jsonPath("$.position.name", Is.is("position 1")))
                .andExpect(jsonPath("$.medicalOrganization.id", Is.is(1)))
                .andExpect(jsonPath("$.medicalOrganization.name", Is.is("Organization 1")))
                .andExpect(jsonPath("$.medicalOrganization.address", Is.is("Organization 1 address")))
                .andExpect(jsonPath("$.building.id", Is.is(1111)))
                .andExpect(jsonPath("$.building.address", Is.is("Building 1 address")))
                .andExpect(jsonPath("$.cabinet.id", Is.is(11111)))
                .andExpect(jsonPath("$.cabinet.number", Is.is("1")));

        verify(jwtProvider, times(1)).getAuthentication("token");
        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeId(anyLong());
        verify(personFeignClient, times(1)).getPersonShortDto(anyLong());
        verify(structureFeignClient, times(1)).getDoctorsPositionByEmployeeId(anyLong());
        verify(structureFeignClient, times(1)).getOrganizationById(anyLong());
        verify(structureFeignClient, times(1)).findCabinetByPositionId(anyLong());
        verify(structureFeignClient, times(1)).findBuildingByCabinetId(anyLong());

    }

    @ParameterizedTest
    @ValueSource(longs = {1001L, 1002L})
    void doctor_notAuthorized(long employeeId) throws Exception {
        Doctor doctor = doctorService.findDoctorById(employeeId);
        UUID userId = UUID.fromString("63fcae3f-ae3c-48e8-b073-b91a2af624b5");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT"), new Role("DOCTOR"), new Role("DIRECTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        get("/api/medical/doctor/by/doctor")
                                .param("doctorId", String.valueOf(employeeId))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isUnauthorized())
                .andExpect(result -> Assertions.assertNotEquals(jwtInfoToken.getUserId(), doctor.getUserId()));

        verifyNoInteractions(personFeignClient);
        verifyNoInteractions(structureFeignClient);
    }

    @ParameterizedTest
    @ValueSource(longs = {1006L, 1007L})
    void doctorIsPresentInDatabase_false(long employeeId) throws Exception {
        UUID userId = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT"), new Role("DOCTOR"), new Role("DIRECTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        get("/api/medical/doctor/by/doctor")
                                .param("doctorId", String.valueOf(employeeId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken)
        )
                        .andExpect(status().isNotFound());

        verifyNoInteractions(personFeignClient);
        verifyNoInteractions(structureFeignClient);
    }

    @ParameterizedTest
    @ValueSource(longs = {1001L, 1002L, 1003L, 1004L})
    void employeeStatus_FIRED(long employeeId) throws Exception {
        Doctor doctor = doctorService.findDoctorById(employeeId);
        UUID userId = doctor.getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT"), new Role("DOCTOR"), new Role("DIRECTOR")));
        jwtInfoToken.setAuthenticated(true);

        GetEmployeeStatusDto mockStatusDto = new GetEmployeeStatusDto(employeeId, EmployeeStatus.FIRED.name());

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);
        when(structureFeignClient.getEmployeeStatusByEmployeeId(employeeId)).thenReturn(mockStatusDto);

        mockMvc.perform(
                        get("/api/medical/doctor/by/doctor")
                                .param("doctorId", String.valueOf(employeeId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken)
        )
                .andExpect((status().isBadRequest()))
                .andExpect(result -> Assertions.assertEquals(jwtInfoToken.getUserId(), userId))
                .andExpect(result -> Assertions.assertNotNull(doctor))
                .andExpect(rezult -> Assertions.assertEquals(mockStatusDto.status(), EmployeeStatus.FIRED.name()));

        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeId(anyLong());
        verifyNoInteractions(personFeignClient);
    }


    @ParameterizedTest
    @ValueSource(longs = {1004L})
    void doctorIsAuthorized_fail(long employeeId) throws Exception {
        Doctor doctor = doctorService.findDoctorById(employeeId);
        UUID userId = doctor.getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(UUID.fromString("63fcae3f-ae3c-48e8-b073-b91a2af624b5"));
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT"), new Role("DOCTOR"), new Role("DIRECTOR")));

        if (!jwtInfoToken.getUserId().equals(userId)) {
            when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
            when(jwtProvider.validateAccessToken("token")).thenReturn(false);
        }

        mockMvc.perform(
                        get("/api/medical/doctor")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", "Bearer token")
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(personFeignClient);
        verifyNoInteractions(structureFeignClient);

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