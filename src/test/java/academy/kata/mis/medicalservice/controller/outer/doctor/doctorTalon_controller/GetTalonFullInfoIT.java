package academy.kata.mis.medicalservice.controller.outer.doctor.doctorTalon_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.model.enums.Gender;
import academy.kata.mis.medicalservice.repository.TalonRepository;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@Sql(value = "/scripts/controller/outer/doctor/doctorTalon_controller/GetTalonFullInfo.sql",
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(value = "/scripts/clear.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class GetTalonFullInfoIT extends ContextIT {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TalonRepository talonRepository;
    @MockBean
    private JwtProvider jwtProvider;
    @MockBean
    private PersonFeignClient personFeignClient;
    private final String accessToken = "Bearer token";

    private JwtAuthentication buildAuth(UUID userId) {
        JwtAuthentication jwt = new JwtAuthentication();
        jwt.setUserId(userId);
        jwt.setRoles(Set.of(new Role("DOCTOR")));
        jwt.setAuthenticated(true);
        return jwt;
    }

    @Test
    void getTalonFullInfo_success_withPatient() throws Exception {
        Talon talon = talonRepository.findById(55L)
                .orElseThrow(() -> new IllegalStateException("Talon 55 not found"));
        UUID doctorUserId = talon.getDoctor().getUserId();

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(buildAuth(doctorUserId));

        when(personFeignClient.getPersonShortDto(talon.getPatient().getPersonId()))
                .thenReturn(PersonShortDto.builder()
                        .personId(talon.getPatient().getPersonId())
                        .firstName("Ivan")
                        .lastName("Ivanov")
                        .patronymic("Ivanovich")
                        .gender(Gender.MALE)
                        .birthday(LocalDate.of(1970, 1, 1))
                        .build());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        String expectedDateTime = talon.getDatetime()
                .truncatedTo(ChronoUnit.SECONDS)
                .format(formatter);
        mockMvc.perform(get("/api/medical/doctor/talon/full-info")
                        .param("talonId", talon.getId().toString())
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.talon.id").value(talon.getId().intValue()))
                .andExpect(jsonPath("$.talon.dateTime").value(expectedDateTime)) // Используем новый формат
                .andExpect(jsonPath("$.talon.patient").exists())
                .andExpect(jsonPath("$.talon.patient.patientId").value(talon.getPatient().getPersonId()))
                .andExpect(jsonPath("$.talon.patient.person").exists())
                .andExpect(jsonPath("$.talon.patient.person.personId").value(talon.getPatient().getPersonId()))
                .andExpect(jsonPath("$.talon.patient.person.firstName").value("Ivan"))
                .andExpect(jsonPath("$.talon.patient.person.lastName").value("Ivanov"))
                .andExpect(jsonPath("$.talon.patient.person.patronymic").value("Ivanovich"))
                .andExpect(jsonPath("$.talon.patient.person.gender").value("MALE"))
                .andExpect(jsonPath("$.talon.patient.person.birthday").value("1970-01-01"));
    }

    @Test
    void getTalonFullInfo_success_withoutPatient() throws Exception {
        Talon talon = talonRepository.findById(56L)
                .orElseThrow(() -> new IllegalStateException("Talon 56 not found"));
        UUID doctorUserId = talon.getDoctor().getUserId();
        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(buildAuth(doctorUserId));
        mockMvc.perform(get("/api/medical/doctor/talon/full-info")
                        .param("talonId", talon.getId().toString())
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.talon.id").value(talon.getId().intValue()))
                .andExpect(jsonPath("$.talon.patient").isEmpty());
    }


    @Test
    void getTalonFullInfo_forbidden_wrongDoctor() throws Exception {
        Talon talon = talonRepository.findById(55L)
                .orElseThrow(() -> new IllegalStateException("Talon 55 not found"));
        UUID anotherDoctor = UUID.randomUUID();
        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(buildAuth(anotherDoctor));
        mockMvc.perform(get("/api/medical/doctor/talon/full-info")
                        .param("talonId", talon.getId().toString())
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void getTalonFullInfo_unauthorized_noToken() throws Exception {
        mockMvc.perform(get("/api/medical/doctor/talon/full-info")
                        .param("talonId", "55")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void getTalonFullInfo_notFound() throws Exception {
        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(buildAuth(UUID.randomUUID()));
        mockMvc.perform(get("/api/medical/doctor/talon/full-info")
                        .param("talonId", "9999")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }




}
