package academy.kata.mis.medicalservice.controller.outer.patient.patient_doctor_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.util.JwtProvider;
import com.fasterxml.jackson.core.JsonProcessingException;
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
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ContextConfiguration
@Sql(scripts = "classpath:scripts/controller/outer/patient/patient_doctor_controller/GetDoctorsTalons.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "classpath:scripts/clear.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
public class GetDoctorsTalonsIT extends ContextIT {

    private static final String URL = "/api/medical/patient/doctor/talons/by/date";
    private static final UUID USER_ID = UUID.fromString("31c2cd49-939a-4227-ae8e-c95b0a4456b6");
    private static final String ACCESS_TOKEN = "Bearer test-token";
    private static final String PATIENT_ID_VALID = "101";
    private static final String PATIENT_ID_INVALID = "999";
    private static final String PATIENT_ID_OTHER_ORG = "102";
    private static final String DOCTOR_ID_VALID = "1001";
    private static final String DOCTOR_ID_OTHER_ORG = "1002";
    private static final LocalDateTime DATE_START = LocalDate.of(2025, 8, 1).atStartOfDay();
    private static final LocalDateTime DATE_END = DATE_START.plusDays(14);
    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private StructureFeignClient structureFeignClient;

    @BeforeEach
    void setUp() throws JsonProcessingException {
        JwtAuthentication jwt = new JwtAuthentication();
        jwt.setUserId(USER_ID);
        jwt.setRoles(Set.of(new Role("PATIENT")));
        jwt.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(ACCESS_TOKEN)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwt);
    }

    @Test
    void shouldReturnFreeTalonsSuccessfully() throws Exception {
        mockDoctorStatus(DOCTOR_ID_VALID, EmployeeStatus.WORK);
        performRequest(PATIENT_ID_VALID, DOCTOR_ID_VALID, "2025-08-01T00:00:00", "2025-08-30T00:00:00")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount").value(4))
                .andExpect(jsonPath("$.days.length()").value(3))
                .andExpect(jsonPath("$.days[0].talons.length()").value(2))
                .andExpect(jsonPath("$.days[1].talons.length()").value(2))
                .andExpect(jsonPath("$.days[0].talons[0].id").value(10001))
                .andExpect(jsonPath("$.days[0].talons[1].id").value(10002));
    }

    @Test
    void shouldReturnBadRequest_whenStartAfterEnd() throws Exception {
        performRequest(PATIENT_ID_VALID, DOCTOR_ID_VALID, "2025-07-30T00:00:00", "2025-07-28T00:00:00")
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Некорректный диапазон дат"));
    }

    @Test
    void shouldReturnNotFound_whenPatientNotExists() throws Exception {
        performRequest(PATIENT_ID_INVALID, DOCTOR_ID_VALID, "2025-07-28T00:00:00", "2025-07-30T00:00:00")
                .andExpect(status().isNotFound())
                .andExpect(content().string("Пациент с id 999 не найден"));
    }

    @Test
    void shouldReturnForbidden_whenUserMismatch() throws Exception {
        performRequest(PATIENT_ID_OTHER_ORG, DOCTOR_ID_VALID, "2025-07-28T00:00:00", "2025-07-30T00:00:00")
                .andExpect(status().isForbidden())
                .andExpect(content().string("Пользователь не имеет доступа к данным пациента"));
    }

    @Test
    void shouldReturnBadRequest_whenDoctorAndPatientFromDifferentOrg() throws Exception {
        mockDoctorStatus(DOCTOR_ID_OTHER_ORG, EmployeeStatus.WORK);
        performRequest(PATIENT_ID_VALID, DOCTOR_ID_OTHER_ORG, "2025-07-28T00:00:00", "2025-07-30T00:00:00")
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Доктор и пациент находятся в разных организациях"));
    }

    @Test
    void shouldReturnBadRequest_whenDoctorStatusIsNotWork() throws Exception {
        mockDoctorStatus(DOCTOR_ID_VALID, EmployeeStatus.FIRED);
        performRequest(PATIENT_ID_VALID, DOCTOR_ID_VALID, "2025-07-28T00:00:00", "2025-07-30T00:00:00")
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Статус доктора: FIRED"));
    }

    @Test
    void shouldReturnTalonsWithDefaultDatesSuccessfully() throws Exception {
        mockDoctorStatus(DOCTOR_ID_VALID, EmployeeStatus.WORK);
        performRequest(PATIENT_ID_VALID, DOCTOR_ID_VALID, DATE_START.toString(), DATE_END.toString())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount").value(4));
    }

    @Test
    void shouldReturnTalonsInDescendingOrder() throws Exception {
        mockDoctorStatus(DOCTOR_ID_VALID, EmployeeStatus.WORK);
        performRequest(PATIENT_ID_VALID, DOCTOR_ID_VALID, "2025-08-01T00:00:00", "2025-08-04T00:00:00", "DESC", "1", "3")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days[0].date").value("2025-08-03"));
    }

    @Test
    void shouldReturnTalonsFromSecondPage() throws Exception {
        mockDoctorStatus(DOCTOR_ID_VALID, EmployeeStatus.WORK);
        performRequest(PATIENT_ID_VALID, DOCTOR_ID_VALID, "2025-08-01T00:00:00", "2025-08-04T00:00:00", "ASC", "2", "2")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days[0].talons[0].id").value(10007));
    }

    @Test
    void shouldReturnTalonsOnlyForSpecificDay() throws Exception {
        mockDoctorStatus(DOCTOR_ID_VALID, EmployeeStatus.WORK);
        performRequest(PATIENT_ID_VALID, DOCTOR_ID_VALID, "2025-08-02T00:00:00", "2025-08-02T23:59:59", "ASC", "1", "5")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days[0].date").value("2025-08-02"))
                .andExpect(jsonPath("$.days[0].talons.length()").value(2));
    }

    private void mockDoctorStatus(String doctorId, EmployeeStatus status) {
        when(structureFeignClient.getEmployeeStatusByEmployeeId(Long.parseLong(doctorId)))
                .thenReturn(new GetEmployeeStatusDto(Long.parseLong(doctorId), status.name()));
    }

    private ResultActions performRequest(
            String patientId,
            String doctorId,
            String start,
            String end
    ) throws Exception {
        return performRequest(patientId, doctorId, start, end, "ASC", "1", "3");
    }

    private ResultActions performRequest(
            String patientId,
            String doctorId,
            String start,
            String end,
            String order,
            String page,
            String count
    ) throws Exception {
        return mockMvc.perform(get(URL)
                .param("patientId", patientId)
                .param("doctorId", doctorId)
                .param("dateStart", start)
                .param("dateEnd", end)
                .param("order", order)
                .param("page", page)
                .param("count", count)
                .header("Authorization", ACCESS_TOKEN)
                .contentType(MediaType.APPLICATION_JSON));
    }
}
