package academy.kata.mis.medicalservice.controller.outer.doctor.doctorTalon_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.talon.TalonWithPatientDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.model.enums.Gender;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.hamcrest.core.Is;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS, value = "/scripts/controller/outer/doctor/doctorTalon_controller/GetTalonFullInfo.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS, value = "/scripts/clear.sql")

@SpringBootTest
@AutoConfigureMockMvc
@Transactional

public class GetTalonFullInfoIT extends ContextIT {

    @MockBean
    private JwtProvider mockJwtProvider;

    @MockBean
    private PersonFeignClient mockPersonFeignClient;

    @Autowired
    private MockMvc mockMvc;

    private final String accessToken = "Bearer token";

    @Test
    void getTalonFullInfo_success() throws Exception {
        long talonId = 55L;
        UUID doctorUserId = UUID.fromString("5708767e-f51f-4dac-a4c9-828446473aa4");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(doctorUserId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(mockJwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(mockJwtProvider.validateAccessToken("token")).thenReturn(true);
        when(mockJwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        PersonShortDto person = PersonShortDto.builder()
                .personId(101L)
                .firstName("Alice")
                .lastName("Smith")
                .patronymic("null")
                .gender(Gender.FEMALE)
                .birthday(LocalDate.parse("1990-01-01"))
                .build();

        when(mockPersonFeignClient.getPersonShortDto(101L)).thenReturn(person);

        mockMvc.perform(
                        get("/api/medical/doctor/talon/full-info")
                                .param("talonId", String.valueOf(talonId))
                                .principal(jwtInfoToken)
                                .header("Authorization", accessToken)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.talon.id", Is.is((int) talonId)))
                .andExpect(jsonPath("$.talon.patient.person.firstName", Is.is("Alice")));

        verify(mockJwtProvider, times(1)).getAuthentication("token");
        verify(mockPersonFeignClient, times(1)).getPersonShortDto(101L);
    }

    @Test
    void getTalonFullInfo_talon_not_exist() throws Exception {

        Long talonId = 1L;
        UUID userId = UUID.fromString("4b32f6f2-add4-4700-b193-6d502105677b");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(mockJwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(mockJwtProvider.validateAccessToken("token")).thenReturn(true);
        when(mockJwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(get("/api/medical/doctor/talon/full-info")
                        .param("talonId", talonId.toString())
                        .header("Authorization", accessToken))
                        .andExpect(status().isNotFound())
                        .andExpect(content().string("Talon with id: " + talonId + " does not exist"));
    }

    @Test
    void testTalonWithPatientDtoMapping() {

        Long talonId = 55L;
        LocalDateTime testDateTime = LocalDateTime.of(2025, 6, 22, 16, 0);
        Long patientPersonId = 101L;

        Talon mockTalon = new Talon();
        mockTalon.setId(talonId);
        mockTalon.setDatetime(testDateTime);

        Patient mockPatient = new Patient();
        mockPatient.setPersonId(patientPersonId);
        mockTalon.setPatient(mockPatient);

        PersonShortDto personDto = new PersonShortDto(
                patientPersonId, "Иван", "Иванов", "Иванович", Gender.MALE, LocalDate.of(1980, 5, 15)
        );

        TalonWithPatientDto dto = new TalonWithPatientDto(
                mockTalon.getId(),
                mockTalon.getDatetime(),
                new PatientShortDto(mockPatient.getPersonId(), personDto)
        );

        assertEquals(talonId, dto.id());
        assertEquals(testDateTime, dto.dateTime());
        assertNotNull(dto.patient());
        assertEquals(patientPersonId, dto.patient().patientId());
        assertEquals("Иван", dto.patient().person().firstName());
        assertEquals("Иванов", dto.patient().person().lastName());
    }
}
