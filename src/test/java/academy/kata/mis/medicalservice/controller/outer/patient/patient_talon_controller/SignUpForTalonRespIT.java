package academy.kata.mis.medicalservice.controller.outer.patient.patient_talon_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorInformationDto;
import academy.kata.mis.medicalservice.dto.entity.cabinet.CabinetShortDto;
import academy.kata.mis.medicalservice.dto.entity.department.DepartmentDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.enums.Gender;
import academy.kata.mis.medicalservice.util.JwtProvider;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.ResultActions;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ContextConfiguration
@Sql(scripts = "classpath:scripts/controller/outer/patient/patient_talon_controller/SignUpForTalonResp.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "classpath:scripts/clear.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class SignUpForTalonRespIT extends ContextIT {

    private static final String URL = "/api/medical/patient/talon/sign/up";
    private static final String ACCESS_TOKEN = "Bearer test-token";

    @MockBean
    private JwtProvider jwtProvider;
    @MockBean
    private PersonFeignClient personFeignClient;
    @MockBean
    private StructureFeignClient structureFeignClient;

    @BeforeEach
    void setUp() throws JsonProcessingException {
        when(personFeignClient.getPersonShortDto(anyLong()))
                .thenAnswer(inv -> new PersonShortDto(inv.getArgument(0), "Имя", "Фамилия", "Отчество", Gender.MALE, LocalDate.of(1990, 1, 1)));

        when(structureFeignClient.getDoctorInfo(anyLong()))
                .thenReturn(GetDoctorInformationDto.builder()
                        .positionShortDto(new PositionShortDto(1L, "Терапевт"))
                        .cabinetShortDto(new CabinetShortDto(1L, "101"))
                        .build());

        when(structureFeignClient.getOrganizationById(anyLong()))
                .thenReturn(new OrganizationDto(1L, "Городская поликлиника №1", "ул. Ленина, 10"));

        when(structureFeignClient.getDepartmentDtoById(anyLong()))
                .thenReturn(new DepartmentDto(11L, "Кардиология", "ул. Ленина, 10"));
    }

    private void mockAuth(UUID userId) throws JsonProcessingException {
        JwtAuthentication jwt = new JwtAuthentication();
        jwt.setUserId(userId);
        jwt.setRoles(Set.of(new Role("PATIENT")));
        jwt.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(ACCESS_TOKEN)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwt);
    }

    private ResultActions performRequest(long patientId, long talonId) throws Exception {
        return mockMvc.perform(post(URL)
                .param("patientId", String.valueOf(patientId))
                .param("talonId", String.valueOf(talonId))
                .header("Authorization", ACCESS_TOKEN)
                .contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("Успешная запись")
    void signUpSuccess() throws Exception {
        mockAuth(UUID.fromString("aaaaaaaa-0000-4000-bbbb-123456789abc"));
        performRequest(106, 10001)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.talon.id").value(10001));
    }

    @Test
    @DisplayName("Талон занят другим пациентом")
    void talonOccupied() throws Exception {
        mockAuth(UUID.fromString("31c2cd49-939a-4227-ae8e-c95b0a4456b6"));
        performRequest(103, 10002)
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Талон уже занят другим пациентом"));
    }

    @Test
    @DisplayName("Талон в прошлом")
    void talonInPast() throws Exception {
        mockAuth(UUID.fromString("31c2cd49-939a-4227-ae8e-c95b0a4456b6"));
        performRequest(103, 10003)
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Талон не актуален"));
    }

    @Test
    @DisplayName("Талон слишком близко по времени")
    void talonTooSoon() throws Exception {
        mockAuth(UUID.fromString("aaaaaaaa-0000-4000-bbbb-123456789abc"));
        performRequest(106, 10007)
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Запись невозможна: осталось меньше 30 минут"));
    }

    @Test
    @DisplayName("Пациент и талон из разных организаций")
    void differentOrganizations() throws Exception {
        mockAuth(UUID.fromString("31c2cd49-939a-4227-ae8e-c95b0a4456b6"));
        performRequest(104, 10001)
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Пациент и талон из разных организаций"));
    }

    @Test
    @DisplayName("Пациент и доктор — один пользователь")
    void patientIsDoctor() throws Exception {
        mockAuth(UUID.fromString("31c2cd49-939a-4227-ae8e-c95b0a4456b6"));
        performRequest(101, 10001)
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Пациент и доктор не могут быть одним лицом"));
    }

    @Test
    @DisplayName("Пациент уже имеет активный талон")
    void patientAlreadyHasTalon() throws Exception {
        mockAuth(UUID.fromString("aaaaaaaa-0000-4000-bbbb-123456789abc"));
        performRequest(107, 10008)
                .andExpect(status().isBadRequest())
                .andExpect(content().string("У вас уже есть активная запись в этом отделении"));
    }
}
