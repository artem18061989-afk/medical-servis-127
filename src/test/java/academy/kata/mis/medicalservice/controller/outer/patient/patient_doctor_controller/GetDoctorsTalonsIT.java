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
    private static final String ACCESS_TOKEN = "Bearer test-token";
    private static final String TOKEN = "token";
    private static final String AUTH_HEADER = "Authorization";
    private static final UUID USER_ID = UUID.fromString("31c2cd49-939a-4227-ae8e-c95b0a4456b6");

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

        when(jwtProvider.getTokenFromRequest(ACCESS_TOKEN)).thenReturn(TOKEN);
        when(jwtProvider.validateAccessToken(TOKEN)).thenReturn(true);
        when(jwtProvider.getAuthentication(TOKEN)).thenReturn(jwt);
    }

    @Test
    void shouldReturnFreeTalonsSuccessfully() throws Exception {
        when(structureFeignClient.getEmployeeStatusByEmployeeId(1003L))
                .thenReturn(new GetEmployeeStatusDto(1003L, EmployeeStatus.WORK.name()));

        performRequest("103", "1003", "2025-07-28T00:00:00", "2025-07-30T00:00:00")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount").value(1))
                .andExpect(jsonPath("$.days.length()").value(1))
                .andExpect(jsonPath("$.days[0].talons.length()").value(1))
                .andExpect(jsonPath("$.days[0].talons[0].id").value(10001));
    }

    @Test
    void shouldReturnBadRequest_whenStartAfterEnd() throws Exception {
        performRequest("103", "1003", "2025-07-30T00:00:00", "2025-07-28T00:00:00")
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Некорректный диапазон дат"));
    }

    @Test
    void shouldReturnNotFound_whenPatientNotExists() throws Exception {
        performRequest("999", "1003", "2025-07-28T00:00:00", "2025-07-30T00:00:00")
                .andExpect(status().isNotFound())
                .andExpect(content().string("Пациент с id 999 не найден"));
    }

    @Test
    void shouldReturnForbidden_whenUserMismatch() throws Exception {
        performRequest("105", "1003", "2025-07-28T00:00:00", "2025-07-30T00:00:00")
                .andExpect(status().isForbidden())
                .andExpect(content().string("Пользователь не имеет доступа к данным пациента"));
    }

    @Test
    void shouldReturnBadRequest_whenDoctorAndPatientFromDifferentOrg() throws Exception {
        when(structureFeignClient.getEmployeeStatusByEmployeeId(1004L))
                .thenReturn(new GetEmployeeStatusDto(1004L, EmployeeStatus.WORK.name()));

        performRequest("103", "1004", "2025-07-28T00:00:00", "2025-07-30T00:00:00")
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Доктор и пациент находятся в разных организациях"));
    }

    @Test
    void shouldReturnBadRequest_whenDoctorStatusIsNotWork() throws Exception {
        when(structureFeignClient.getEmployeeStatusByEmployeeId(1003L))
                .thenReturn(new GetEmployeeStatusDto(1003L, EmployeeStatus.FIRED.name()));

        performRequest("103", "1003", "2025-07-28T00:00:00", "2025-07-30T00:00:00")
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Статус доктора: "+EmployeeStatus.FIRED.name()));
    }

    private ResultActions performRequest(String patientId, String doctorId, String start, String end) throws Exception {
        return mockMvc.perform(get(URL)
                .param("patientId", patientId)
                .param("doctorId", doctorId)
                .param("dateStart", start)
                .param("dateEnd", end)
                .param("page", "1")
                .param("count", "3")
                .param("order", "ASC")
                .header(AUTH_HEADER, ACCESS_TOKEN)
                .contentType(MediaType.APPLICATION_JSON));
    }
}