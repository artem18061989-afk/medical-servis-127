package academy.kata.mis.medicalservice.controller.outer.doctor.doctor_visit_rest_controller;
import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.entity.Visit;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.repository.MedicalServiceDepRepository;
import academy.kata.mis.medicalservice.service.VisitService;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Set;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, value = "/scripts/controller/outer/doctor/doctor_visit_rest_controller/GetUpdateVisit.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD, value = "/scripts/clear.sql")
public class GetUpdateVisitIT extends ContextIT {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private VisitService visitService;
    @MockBean
    private JwtProvider jwtProvider;
    @Autowired
    private MedicalServiceDepRepository medicalServiceDepRepository;

    private final String accessToken = "Bearer token";
    private final Long visitIdtest = 1L;
    private final Long visitIdBlocked = 2L;
    private final UUID doctorIdtest = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private final UUID foreignUserId = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Test
    void updateVisit_success() throws Exception {
        Visit visit = visitService.findByVisitId(visitIdtest)
                .orElseThrow();

        Doctor doctor = visit.getDoctor();
        UUID doctorUserId = doctor.getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(doctorUserId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        put("/api/medical/doctor/visit/update")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "visitId": %d,
                                    "medicalServicesDepIds": [%d],
                                    "isClosed": true
                                }
                                """.formatted(visitIdtest, 10))
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visit.visitId").value(visitIdtest))
                .andExpect(jsonPath("$.visit.medicalServices[0].name").value("Приём"));
    }

    @Test
    void updateVisit_serviceNotBelongingToDoctor_shouldThrow() throws Exception {
        Visit visit = visitService.findByVisitId(visitIdtest).orElseThrow();
        Doctor doctor = visit.getDoctor();
        UUID doctorUserId = doctor.getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(doctorUserId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        put("/api/medical/doctor/visit/update")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "visitId": %d,
                                    "medicalServicesDepIds": [%d],
                                    "isClosed": true
                                }
                                """.formatted(visitIdtest, 20))
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isBadRequest())
                .andExpect(result -> assertTrue(result.getResolvedException() instanceof IllegalArgumentException))
                .andExpect(result -> assertTrue(result.getResolvedException().getMessage()
                        .contains("не принадлежит отделению доктора")));
    }

    @Test
    void updateVisit_visitNotFound_shouldThrow() throws Exception {
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(doctorIdtest);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        put("/api/medical/doctor/visit/update")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "visitId": 9999,
                                    "medicalServicesDepIds": [10],
                                    "isClosed": true
                                }
                                """)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isBadRequest())
                .andExpect(result -> assertTrue(result.getResolvedException() instanceof IllegalArgumentException))
                .andExpect(result -> assertEquals("Visit not found", result.getResolvedException().getMessage()));
    }

    @Test
    void updateVisit_doctorNotFromVisit_shouldThrow() throws Exception {
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(foreignUserId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        put("/api/medical/doctor/visit/update")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "visitId": %d,
                                    "medicalServicesDepIds": [10],
                                    "isClosed": true
                                }
                                """.formatted(visitIdtest))
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void updateVisit_appealBlocked_shouldThrow() throws Exception {
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(doctorIdtest);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        put("/api/medical/doctor/visit/update")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "visitId": %d,
                                    "medicalServicesDepIds": [10],
                                    "isClosed": true
                                }
                                """.formatted(visitIdBlocked))
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Обращение недоступно или заблокировано"));
    }

    @Test
    void updateVisit_serviceDisabled_shouldThrow() throws Exception {
        Visit visit = visitService.findByVisitId(visitIdtest).orElseThrow();
        Doctor doctor = visit.getDoctor();
        Hibernate.initialize(doctor.getDepartment());
        UUID doctorUserId = doctor.getUserId();

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(doctorUserId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        MedicalServiceDep service = medicalServiceDepRepository.findById(20L).orElseThrow();
        service.setUsableStatus(UsableStatus.DISABLE);
        service.setDepartment(doctor.getDepartment());

        mockMvc.perform(
                        put("/api/medical/doctor/visit/update")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "visitId": %d,
                                    "medicalServicesDepIds": [30],
                                    "isClosed": true
                                }
                                """.formatted(visitIdtest))
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Услуга 30 неактивна"));
    }
}