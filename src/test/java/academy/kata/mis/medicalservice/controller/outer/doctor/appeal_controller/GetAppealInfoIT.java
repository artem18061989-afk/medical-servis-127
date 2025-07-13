package academy.kata.mis.medicalservice.controller.outer.doctor.appeal_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetEmployeeStatusAndPositionShortDtoResp;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.enums.Gender;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, value = "/scripts/controller/outer/doctor/doctor_controller/GetAppealInfoIT.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD, value = "/scripts/clear.sql")
public class GetAppealInfoIT extends ContextIT {
    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private StructureFeignClient structureFeignClient;

    @MockBean
    private PersonFeignClient personFeignClient;

    @Test
    void getAppealInfo_success() throws Exception {
        long doctorId = 1001L;
        long appealId = 1L;
        long patientId = 150L;
        UUID doctorUuid = UUID.fromString("63fcae3f-ae3c-48e8-b073-b91a2af624b5");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(doctorUuid);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT"), new Role("DOCTOR"), new Role("DIRECTOR")));
        jwtInfoToken.setAuthenticated(true);

        GetEmployeeStatusAndPositionShortDtoResp mockStatusAndPositionShort = GetEmployeeStatusAndPositionShortDtoResp.builder()
                .status(EmployeeStatus.WORK)
                .positionShortDto(new PositionShortDto(1, "MEDICAL_STAFF"))
                .build();

        List<PersonShortDto> mockPersonShortDtos = new ArrayList<>();
        PersonShortDto doctorPersonShortDto = PersonShortDto.builder()
                .personId(2001)
                .firstName("doctorName1")
                .lastName("doctorLastName1")
                .gender(Gender.MALE)
                .birthday(LocalDate.now())
                .build();
        PersonShortDto patientPersonShortDto = PersonShortDto.builder()
                .personId(patientId)
                .firstName("personName1")
                .lastName("personLastName1")
                .gender(Gender.MALE)
                .birthday(LocalDate.now())
                .build();
        mockPersonShortDtos.add(doctorPersonShortDto);
        mockPersonShortDtos.add(patientPersonShortDto);

        // Mock вызовы Feign клиентов
        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(anyLong()))
                .thenReturn(mockStatusAndPositionShort);
        when(personFeignClient.getPersonShortDtos(anyList()))
                .thenReturn(mockPersonShortDtos);

        // Mock JWT провайдера
        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        String accessToken = "Bearer token";
        mockMvc.perform(get("/api/medical/doctor/appeal/info")
                        .param("appealId", String.valueOf(appealId))
                        .param("doctorId", String.valueOf(doctorId))
                        .param("patientId", String.valueOf(patientId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken)
                )
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.appealId").value(appealId))
                .andExpect(jsonPath("$.appealStatus").value(AppealStatus.OPEN.name()))
                .andExpect(jsonPath("$.patient.patientId").value(patientId))
                .andExpect(jsonPath("$.patient.person.personId").value(patientId))
                .andExpect(jsonPath("$.patient.person.firstName").value("personName1"))
                .andExpect(jsonPath("$.patient.person.lastName").value("personLastName1"))
                .andExpect(jsonPath("$.disease.diseaseDepId").value(6))
                .andExpect(jsonPath("$.disease.diseaseId").value(6))
                .andExpect(jsonPath("$.disease.name").value("name6"))
                .andExpect(jsonPath("$.disease.identifier").value("identifier6"))
                .andExpect(jsonPath("$.visits[*].visitId").value(containsInAnyOrder(1)))
                .andExpect(jsonPath("$.visits[*].visitTime").value(containsInAnyOrder(
                        "2025-06-04T19:29:01.315459"
                )))
                .andExpect(jsonPath("$.visits[*].doctor.doctorId").value(containsInAnyOrder(1001)))
                .andExpect(jsonPath("$.visits[*].doctor.person.personId").value(containsInAnyOrder(2001)))
                .andExpect(jsonPath("$.visits[*].doctor.person.firstName").value(containsInAnyOrder("doctorName1")))
                .andExpect(jsonPath("$.visits[*].doctor.person.lastName").value(containsInAnyOrder("doctorLastName1")))
                .andExpect(jsonPath("$.visits[*].doctor.person.gender").value(containsInAnyOrder(Gender.MALE.name())))
                .andExpect(jsonPath("$.visits[*].doctor.position.id").value(containsInAnyOrder(1)))
                .andExpect(jsonPath("$.visits[*].doctor.position.name").value(containsInAnyOrder("MEDICAL_STAFF")));

        verify(personFeignClient, times(1)).getPersonShortDtos(anyList());
        verify(structureFeignClient, times(1)).getEmployeeStatusAndPositionShortDtoByEmployeeId(anyLong());
    }
}

