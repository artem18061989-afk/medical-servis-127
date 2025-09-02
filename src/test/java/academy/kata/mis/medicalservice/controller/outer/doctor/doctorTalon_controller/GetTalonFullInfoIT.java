package academy.kata.mis.medicalservice.controller.outer.doctor.doctorTalon_controller;

import academy.kata.mis.emailmessageclient.service.KafkaEmailMessageClient;
import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorCurrentDayTalonsResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetEmployeeStatusAndPositionShortDtoResp;
import academy.kata.mis.medicalservice.dto.entity.day.DayWithDoctorsDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorWithTalonsShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.dto.entity.talon.TalonShortDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.repository.DoctorRepository;
import academy.kata.mis.medicalservice.service.DoctorBusinessService;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.hamcrest.core.Is;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS, value = "/scripts/controller/outer/doctor/doctorTalon_controller/GetTalonFullInfo.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS, value = "/scripts/clear.sql")

@SpringBootTest
@AutoConfigureMockMvc
@Transactional

public class GetTalonFullInfoIT extends ContextIT {

    @MockBean
    private KafkaEmailMessageClient kafkaEmailMessageClient;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private StructureFeignClient structureFeignClient;

    @MockBean
    private DoctorBusinessService doctorBusinessService;

    @Autowired
    private DoctorRepository doctorRepository;

    private final String accessToken = "Bearer token";

    @Test
    void getDoctorCurrentDayTalons_success() throws Exception {
        Doctor doctor = doctorRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No doctors in DB"));

        Long doctorId = doctor.getEmployeeId();
        UUID userId = doctor.getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        PersonShortDto person = PersonShortDto.builder()
                .personId(2002L)
                .firstName("John")
                .lastName("Doe")
                .build();

        PositionShortDto position = PositionShortDto.builder()
                .id(1L)
                .name("Doctor")
                .build();

        DoctorShortDto doctorShort = DoctorShortDto.builder()
                .doctorId(doctorId)
                .person(person)
                .position(position)
                .build();

        TalonShortDto talon = TalonShortDto.builder()
                .id(51L)
                .time(LocalTime.of(10, 0))
                .isAssigned(false)
                .build();

        DoctorWithTalonsShortDto doctorWithTalons = DoctorWithTalonsShortDto.builder()
                .doctor(doctorShort)
                .talons(List.of(talon))
                .build();

        DayWithDoctorsDto day = DayWithDoctorsDto.builder()
                .date(LocalDate.now())
                .doctors(List.of(doctorWithTalons))
                .build();

        GetDoctorCurrentDayTalonsResp mockResponse = GetDoctorCurrentDayTalonsResp.builder()
                .day(day)
                .build();

        when(doctorBusinessService.getDoctorCurrentDayTalonsResp(any(), any(), any()))
                .thenReturn(mockResponse);

        GetEmployeeStatusAndPositionShortDtoResp statusAndPosition =
                GetEmployeeStatusAndPositionShortDtoResp.builder()
                        .status(EmployeeStatus.WORK)
                        .positionShortDto(position)
                        .build();

        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(doctorId))
                .thenReturn(statusAndPosition);

        mockMvc.perform(
                        get("/api/medical/doctor/talon/current-day")
                                .param("doctorId", doctorId.toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.day.date", Is.is(LocalDate.now().toString())))
                .andExpect(jsonPath("$.day.doctors.length()", Is.is(1)))
                .andExpect(jsonPath("$.day.doctors[0].doctor.doctorId", Is.is(doctorId.intValue())))
                .andExpect(jsonPath("$.day.doctors[0].talons.length()", Is.is(1)))
                .andExpect(jsonPath("$.day.doctors[0].talons[0].id", Is.is(51)));

        verify(jwtProvider, times(1)).getAuthentication("token");
    }

    @Test
    void getDoctorCurrentDayTalons_doctorNotFound() throws Exception {
        Long fakeDoctorId = 9999L;

        // эмулируем авторизацию
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(UUID.randomUUID()); // фиктивный userId
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        // эмулируем ошибку из structureFeignClient
        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(fakeDoctorId))
                .thenThrow(new IllegalArgumentException("Doctor not found"));

        mockMvc.perform(
                        get("/api/medical/doctor/talon/current-day")
                                .param("doctorId", fakeDoctorId.toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isNotFound());
    }

    @Test
    void getDoctorCurrentDayTalons_noTalons() throws Exception {
        Doctor doctor = doctorRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No doctors in DB"));

        Long doctorId = doctor.getEmployeeId();
        UUID userId = doctor.getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        PositionShortDto position = PositionShortDto.builder()
                .id(1L)
                .name("Doctor")
                .build();

        GetDoctorCurrentDayTalonsResp mockResponse = GetDoctorCurrentDayTalonsResp.builder()
                .day(DayWithDoctorsDto.builder()
                        .date(LocalDate.now())
                        .doctors(List.of())
                        .build())
                .build();

        when(doctorBusinessService.getDoctorCurrentDayTalonsResp(any(), any(), any()))
                .thenReturn(mockResponse);

        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(doctorId))
                .thenReturn(GetEmployeeStatusAndPositionShortDtoResp.builder()
                        .status(EmployeeStatus.WORK)
                        .positionShortDto(position)
                        .build());

        mockMvc.perform(
                        get("/api/medical/doctor/talon/current-day")
                                .param("doctorId", doctorId.toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.day.doctors.length()", Is.is(0)));
    }

    @Test
    void getDoctorCurrentDayTalons_unauthorized() throws Exception {
        mockMvc.perform(
                        get("/api/medical/doctor/talon/current-day")
                                .param("doctorId", "1")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "test-user", roles = {"DOCTOR"})
    void getDoctorCurrentDayTalons_doctorFired() throws Exception {

        Doctor doctor = doctorRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No doctors in DB"));

        Long doctorId = doctor.getEmployeeId();

        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(doctorId))
                .thenReturn(GetEmployeeStatusAndPositionShortDtoResp.builder()
                        .status(EmployeeStatus.FIRED)
                        .positionShortDto(PositionShortDto.builder().id(1L).name("Doctor").build())
                        .build());

        mockMvc.perform(
                        get("/api/medical/doctor/talon/current-day")
                                .param("doctorId", doctorId.toString())
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isForbidden());
    }
}
