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
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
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
@Transactional
public class GetUpdateVisitIT extends ContextIT {

    @PersistenceContext
    private EntityManager em;

    @MockBean
    private JwtProvider jwtProvider;

    private final String accessToken = "Bearer token";
    private final Long visitIdtest = 401L;
    private final Long visitIdBlocked = 402L;
    private final UUID doctorIdtest = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private final UUID foreignUserId = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Test
    void updateVisit_success() throws Exception {
        Visit visit = em.find(Visit.class, visitIdtest);
        if (visit == null) throw new IllegalArgumentException("Visit not found");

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
                                        """.formatted(visitIdtest, 201))
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visit.visitId").value(visitIdtest))
                .andExpect(jsonPath("$.visit.medicalServices[0].name").value("Приём"));
    }

    @Test
    void updateVisit_serviceNotBelongingToDoctor_shouldThrow() throws Exception {
        Visit visit = em.find(Visit.class, visitIdtest);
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
                                        """.formatted(visitIdtest, 202)) // услуга в другом отделении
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
                                            "medicalServicesDepIds": [201],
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
                                            "medicalServicesDepIds": [201],
                                            "isClosed": true
                                        }
                                        """.formatted(visitIdtest))
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void updateVisit_appealBlocked_shouldThrow() throws Exception {
        Visit visit = em.find(Visit.class, visitIdBlocked); // 402L
        UUID doctorUserId = visit.getDoctor().getUserId();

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
                                            "visitId": 402,
                                            "medicalServicesDepIds": [201],
                                            "isClosed": true
                                        }
                                        """)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isBadRequest())
                .andExpect(result -> assertTrue(result.getResolvedException() instanceof IllegalStateException))
                .andExpect(result -> assertEquals("Обращение заблокировано",
                        result.getResolvedException().getMessage()));
    }

    @Test
    void updateVisit_serviceDisabled_shouldThrow() throws Exception {
        Visit visit = em.find(Visit.class, visitIdtest); // 401L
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

        // Делаем услугу 203 неактивной
        MedicalServiceDep service = em.find(MedicalServiceDep.class, 203L);
        service.setUsableStatus(UsableStatus.DISABLE);
        service.setDepartment(doctor.getDepartment());
        em.flush();

        mockMvc.perform(
                        put("/api/medical/doctor/visit/update")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "visitId": 401,
                                            "medicalServicesDepIds": [203],
                                            "isClosed": true
                                        }
                                        """)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isBadRequest())
                .andExpect(result -> assertTrue(result.getResolvedException() instanceof IllegalArgumentException))
                .andExpect(result -> assertEquals("Услуга 203 неактивна",
                        result.getResolvedException().getMessage()));
    }
}