package academy.kata.mis.medicalservice.controller.outer.doctor.doctorTalon_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetEmployeeStatusAndPositionShortDtoResp;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.util.JwtProvider;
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
import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS, value = "/scripts/controller/outer/doctor/doctorTalon_controller/GetDoctorCurrentDayTalons.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS, value = "/scripts/clear.sql")
public class GetDoctorCurrentDayTalons extends ContextIT {
    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private StructureFeignClient structureFeignClient;

    @MockBean
    private PersonFeignClient personFeignClient;

    @Autowired
    private DoctorService doctorService;

    private final String accessToken = "Bearer token";

    @Test
    void getDoctorCurrentDayTalons_doctorStatusIsFired() throws Exception {
        Doctor doctor = doctorService.findDoctorById(1001L);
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

        GetEmployeeStatusAndPositionShortDtoResp dtoResp = GetEmployeeStatusAndPositionShortDtoResp.builder()
                .status(EmployeeStatus.FIRED)
                .positionShortDto(mockPosition)
                .build();

        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(anyLong())).thenReturn(dtoResp);
        when(personFeignClient.getPersonShortDto(doctor.getPersonId())).thenReturn(mockPerson);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        get("/api/medical/doctor/talon/current-day")
                                .param("doctorId", String.valueOf(1001L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("doctor with id: " + doctor.getEmployeeId() + " is fired"));

        verify(jwtProvider, times(1)).getAuthentication("token");
        verify(structureFeignClient, times(1)).getEmployeeStatusAndPositionShortDtoByEmployeeId(anyLong());
    }

    @ParameterizedTest
    @ValueSource(longs = {1002L, 1003})
    void getDoctorCurrentDayTalons_talonsNotExist(long doctorId) throws Exception {
        Doctor doctor = doctorService.findDoctorById(doctorId);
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

        GetEmployeeStatusAndPositionShortDtoResp dtoResp = GetEmployeeStatusAndPositionShortDtoResp.builder()
                .status(EmployeeStatus.WORK)
                .positionShortDto(mockPosition)
                .build();

        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(anyLong())).thenReturn(dtoResp);
        when(personFeignClient.getPersonShortDto(doctor.getPersonId())).thenReturn(mockPerson);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        get("/api/medical/doctor/talon/current-day")
                                .param("doctorId", String.valueOf(doctorId))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.day.doctors[0].talons.length()", is(0)));
    }

    @ParameterizedTest
    @ValueSource(longs = {1002L, 1003L})
    void getDoctorCurrentDayTalons_doctorWrongAuthFail(long doctorId) throws Exception {
        Doctor doctor = doctorService.findDoctorById(1001L);
        UUID userId = doctor.getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT"), new Role("DOCTOR"), new Role("DIRECTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        get("/api/medical/doctor/talon/current-day")
                                .param("doctorId", String.valueOf(doctorId))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("doctor with id " + doctorId + " have wrong authentification"));
    }

    @ParameterizedTest
    @ValueSource(longs = {10020L, 10030L})
    void getDoctorCurrentDayTalons_doctorNotFoundFail(long doctorId) throws Exception {
        Doctor doctor = doctorService.findDoctorById(1001L);
        UUID userId = doctor.getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT"), new Role("DOCTOR"), new Role("DIRECTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        get("/api/medical/doctor/talon/current-day")
                                .param("doctorId", String.valueOf(doctorId))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Doctor not found"));
    }

    @Test
    void getDoctorCurrentDayTalons_success() throws Exception {
        Doctor doctor = doctorService.findDoctorById(1001L);
        UUID userId = doctor.getUserId();
        LocalDate today = LocalDate.now();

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

        GetEmployeeStatusAndPositionShortDtoResp dtoResp = GetEmployeeStatusAndPositionShortDtoResp.builder()
                .status(EmployeeStatus.WORK)
                .positionShortDto(mockPosition)
                .build();

        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(anyLong())).thenReturn(dtoResp);
        when(personFeignClient.getPersonShortDto(doctor.getPersonId())).thenReturn(mockPerson);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        get("/api/medical/doctor/talon/current-day")
                                .param("doctorId", String.valueOf(1001L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andExpect(result -> Assertions.assertEquals(jwtInfoToken.getUserId(), userId))
                .andExpect(result -> Assertions.assertNotNull(doctor))
                .andExpect(result -> Assertions.assertEquals(EmployeeStatus.WORK, dtoResp.status()))
                .andExpect(jsonPath("$.day.date", is(today.toString())))
                .andExpect(jsonPath("$.day.doctors.length()", is(1)))

                .andExpect(jsonPath("$.day.doctors[0].doctor.doctorId", is(1001)))
                .andExpect(jsonPath("$.day.doctors[0].doctor.person.personId", is(2001)))
                .andExpect(jsonPath("$.day.doctors[0].doctor.person.firstName", is(mockPerson.firstName())))
                .andExpect(jsonPath("$.day.doctors[0].doctor.person.lastName", is(mockPerson.lastName())))
                .andExpect(jsonPath("$.day.doctors[0].doctor.person.patronymic", is(mockPerson.patronymic())))
                .andExpect(jsonPath("$.day.doctors[0].doctor.person.gender", is(mockPerson.gender().name())))
                .andExpect(jsonPath("$.day.doctors[0].doctor.person.birthday", is(mockPerson.birthday().toString())))
                .andExpect(jsonPath("$.day.doctors[0].doctor.position.id", is(11)))
                .andExpect(jsonPath("$.day.doctors[0].doctor.position.name", is(mockPosition.name())))

                .andExpect(jsonPath("$.day.doctors[0].talons.length()", is(3)))
                .andExpect(jsonPath("$.day.doctors[0].talons[?(@.id == 52)].id", hasItem(52)))
                .andExpect(jsonPath("$.day.doctors[0].talons[?(@.id == 54)].id", hasItem(54)))
                .andExpect(jsonPath("$.day.doctors[0].talons[*].isAssigned", everyItem(is(true))))
                .andExpect(jsonPath("$.day.doctors[0].talons[*].time", everyItem(notNullValue())));

        verify(jwtProvider, times(1)).getAuthentication("token");
        verify(structureFeignClient, times(1)).getEmployeeStatusAndPositionShortDtoByEmployeeId(anyLong());
        verify(personFeignClient, times(1)).getPersonShortDto(anyLong());
    }
}
