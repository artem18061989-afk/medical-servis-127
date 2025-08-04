package academy.kata.mis.medicalservice.controller.outer.doctor.doctorTalon_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.talon.TalonWithPatientDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.model.entity.Department;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.model.enums.Gender;
import academy.kata.mis.medicalservice.service.TalonService;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS, value = "/scripts/clear.sql")
@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS, value = "/scripts/controller/outer/doctor/doctorTalon_controller/GetTalonFullInfo.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS, value = "/scripts/clear.sql")

@SpringBootTest
@AutoConfigureMockMvc
@Transactional

public class GetTalonFullInfoIT extends ContextIT {

    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private PersonFeignClient personFeignClient;

    @MockBean
    private TalonService talonService;

    private final String accessToken = "Bearer token";

    @Test
    void getTalonFullInfo_talon_not_exist() throws Exception {

        Long talonId = 1L;
        UUID userId = UUID.fromString("4b32f6f2-add4-4700-b193-6d502105677b");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(get("/api/medical/doctor/talon/full-info")
                        .param("talonId", talonId.toString())
                        .header("Authorization", accessToken))
                        .andExpect(status().isNotFound())
                        .andExpect(content().string("Talon with id: " + talonId + " does not exist"));
    }

    @Test
    void getTalonFullInfo_talon_exist() throws Exception {
        // 1. Подготовка данных
        Long talonId = 55L;
        UUID doctorUserId = UUID.fromString("5708767e-f51f-4dac-a4c9-828446473aa4");
        Long patientPersonId = 1L;
        LocalDateTime testDateTime = LocalDateTime.now();


        Doctor mockDoctor = new Doctor();
        mockDoctor.setEmployeeId(1002L);
        mockDoctor.setPersonId(2002L);
        mockDoctor.setUserId(doctorUserId);
        mockDoctor.setDepartment(new Department());

        Patient mockPatient = new Patient();
        mockPatient.setPersonId(patientPersonId);

        Talon mockTalon = new Talon();
        mockTalon.setId(talonId);
        mockTalon.setDoctor(mockDoctor);
        mockTalon.setPatient(mockPatient);
        mockTalon.setDatetime(testDateTime);


        PersonShortDto mockPersonDto = new PersonShortDto(
                patientPersonId, "Test", "User", null, Gender.FEMALE, LocalDate.now()
        );


        when(talonService.findTalonById(talonId)).thenReturn(Optional.of(mockTalon));
        when(personFeignClient.getPersonShortDto(patientPersonId)).thenReturn(mockPersonDto);


        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(doctorUserId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);


        mockMvc.perform(get("/api/medical/doctor/talon/full-info")
                        .param("talonId", talonId.toString())
                        .header("Authorization", accessToken))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.talon.id").value(talonId.intValue()))
                .andExpect(jsonPath("$.talon.dateTime").exists())
                .andExpect(jsonPath("$.talon.patient.patientId").value(patientPersonId.intValue()));
    }

    @Test
    void getTalonFullInfo_talonExistsAndDoctorIsOwner() throws Exception {

        Long talonId = 55L;
        UUID doctorUserId = UUID.fromString("5708767e-f51f-4dac-a4c9-828446473aa4"); // Доктор 1002
        Long patientPersonId = 101L;
        Long doctorEmployeeId = 1002L;
        Long doctorPersonId = 2002L;
        Long departmentId = 10L;
        LocalDateTime testDateTime = LocalDateTime.of(2025, 6, 22, 16, 0);


        Department mockDepartment = new Department();
        mockDepartment.setDepartmentId(departmentId);

        Doctor mockDoctor = new Doctor();
        mockDoctor.setEmployeeId(doctorEmployeeId);
        mockDoctor.setPersonId(doctorPersonId);
        mockDoctor.setUserId(doctorUserId);
        mockDoctor.setDepartment(mockDepartment);

        Patient mockPatient = new Patient();
        mockPatient.setPersonId(patientPersonId);

        Talon mockTalon = new Talon();
        mockTalon.setId(talonId);
        mockTalon.setDoctor(mockDoctor);
        mockTalon.setPatient(mockPatient);
        mockTalon.setDatetime(testDateTime);


        PersonShortDto mockPersonDto = new PersonShortDto(
                patientPersonId, "Иван", "Иванов", "Иванович", Gender.MALE, LocalDate.of(1980, 5, 15)
        );


        when(talonService.findTalonById(talonId)).thenReturn(Optional.of(mockTalon));
        when(personFeignClient.getPersonShortDto(patientPersonId)).thenReturn(mockPersonDto);


        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(doctorUserId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);


        mockMvc.perform(get("/api/medical/doctor/talon/full-info")
                        .param("talonId", talonId.toString())
                        .header("Authorization", accessToken))
                .andDo(print()) // Для отладки
                .andExpect(status().isOk())
                // Проверка структуры ответа
                .andExpect(jsonPath("$.talon.id").value(talonId.intValue())) // Должен быть 55
                .andExpect(jsonPath("$.talon.dateTime").value("2025-06-22T16:00:00"))
                // Проверка данных пациента
                .andExpect(jsonPath("$.talon.patient.patientId").value(patientPersonId.intValue()))
                .andExpect(jsonPath("$.talon.patient.person.personId").value(patientPersonId.intValue()))
                .andExpect(jsonPath("$.talon.patient.person.firstName").value("Иван"))
                .andExpect(jsonPath("$.talon.patient.person.lastName").value("Иванов"))
                // Проверка вызовов зависимостей
                .andDo(result -> {
                    verify(talonService).findTalonById(talonId);
                    verify(personFeignClient).getPersonShortDto(patientPersonId);
                });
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
