package academy.kata.mis.medicalservice.controller.outer.director.director_analytic_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.dto.request.ReportGenerationRequest;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.messaging.KafkaReportLinkConsumer;
import academy.kata.mis.medicalservice.model.enums.ReportFormat;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.net.URI;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS,
        value = "/scripts/controller/outer/director/director_analytic_controller/CreateReportForPatients.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS, value = "/scripts/clear.sql")
public class CreateReportForPatientsIT extends ContextIT {

    private final String accessToken = "Bearer token";

    @MockBean private JwtProvider jwtProvider;
    @MockBean private StructureFeignClient structureFeignClient;
    @MockBean private KafkaReportLinkConsumer reportLinkConsumer;

    @Autowired
    private DoctorService doctorService;

    private final UUID directorUserId = UUID.fromString("ac9360fd-75ba-46c1-81dd-b9f54962aca5");

    private JwtAuthentication createJwtAuth() {
        JwtAuthentication jwtAuth = new JwtAuthentication();
        jwtAuth.setUserId(directorUserId);
        jwtAuth.setRoles(Set.of(new Role("DIRECTOR")));
        jwtAuth.setAuthenticated(true);
        return jwtAuth;
    }

    @ParameterizedTest
    @ValueSource(longs = {1L})
    void createReportForPatients_success(long doctorId) throws Exception {
        // given
        JwtAuthentication jwtAuth = createJwtAuth();

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtAuth);

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(Set.of(doctorId)))
                .thenReturn(List.of(new GetEmployeeStatusDto(doctorId, "WORK")));
        when(structureFeignClient.isDirectorOrIODirector(doctorId)).thenReturn(true);

        doNothing().when(reportKafkaClient).send(any());

        URI expectedLink = URI.create("http://localhost:9000/documents/1/29c732cb-5037-4409-858d-2322cf221aa9");
        when(reportLinkConsumer.waitForReportLink(doctorId))
                .thenReturn(CompletableFuture.completedFuture(expectedLink));

        // when + then
        mockMvc.perform(post("/api/medical/director/analytic/visits-report")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "doctorId": 1,
                          "reportFormat": "PDF",
                          "doctorsId": [1, 2, 3, 4],
                          "dateStart": "2025-08-01",
                          "dateEnd": "2025-08-31"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.link").value(expectedLink.toString()));

        // Проверка Kafka
        verify(reportKafkaClient, times(1)).send(argThat(req -> {
            if (!(req instanceof ReportGenerationRequest r)) return false;

            Long visits1 = r.visitsCountByDoctor().get(1L);
            Long visits2 = r.visitsCountByDoctor().get(2L);
            Long visits3 = r.visitsCountByDoctor().get(3L);
            Long visits4 = r.visitsCountByDoctor().get(4L);
            Long deptVisits = r.visitsCountByDepartment().get(1L);
            Integer uniquePatients = r.uniquePatientsCountByOrg().get(1L);
            Long createdAppeals = r.createdAppealsByOrg().get(1L);
            Long closedAppeals = r.closedAppealsByOrg().get(1L);

            return visits1 != null && visits1 == 115L &&
                    visits2 != null && visits2 == 112L &&
                    visits3 != null && visits3 == 132L &&
                    visits4 != null && visits4 == 111L &&
                    deptVisits != null && deptVisits == 470L &&
                    uniquePatients != null && uniquePatients == 1 &&
                    createdAppeals != null && createdAppeals == 55L &&
                    closedAppeals != null && closedAppeals == 94L;
        }));
    }

    @ParameterizedTest
    @ValueSource(longs = {1L})
    void createReportForPatients_doctorNotDirector_forbidden(long doctorId) throws Exception {
        JwtAuthentication jwtAuth = createJwtAuth();

        when(jwtProvider.getTokenFromRequest(any())).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtAuth);

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(Set.of(doctorId)))
                .thenReturn(List.of(new GetEmployeeStatusDto(doctorId, "WORK")));
        when(structureFeignClient.isDirectorOrIODirector(doctorId)).thenReturn(false);

        mockMvc.perform(post("/api/medical/director/analytic/visits-report")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "doctorId": 1,
                                  "reportFormat": "PDF",
                                  "doctorsId": [1],
                                  "dateStart": "2025-08-01",
                                  "dateEnd": "2025-08-31"
                                }
                                """))
                .andExpect(status().isForbidden());

        verifyNoInteractions(reportKafkaClient);
        verifyNoInteractions(reportLinkConsumer);
    }

    @ParameterizedTest
    @ValueSource(longs = {1L})
    void createReportForPatients_invalidDateRange_badRequest(long doctorId) throws Exception {
        JwtAuthentication jwtAuth = createJwtAuth();

        when(jwtProvider.getTokenFromRequest(any())).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtAuth);

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(Set.of(doctorId)))
                .thenReturn(List.of(new GetEmployeeStatusDto(doctorId, "WORK")));
        when(structureFeignClient.isDirectorOrIODirector(doctorId)).thenReturn(true);

        mockMvc.perform(post("/api/medical/director/analytic/visits-report")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "doctorId": 1,
                                  "reportFormat": "PDF",
                                  "doctorsId": [1],
                                  "dateStart": "2025-08-31",
                                  "dateEnd": "2025-08-01"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(reportKafkaClient);
        verifyNoInteractions(reportLinkConsumer);
    }

    @ParameterizedTest
    @ValueSource(longs = {999L})
    void createReportForPatients_doctorNotFound_notFound(long doctorId) throws Exception {
        JwtAuthentication jwtAuth = createJwtAuth();

        when(jwtProvider.getTokenFromRequest(any())).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtAuth);

        mockMvc.perform(post("/api/medical/director/analytic/visits-report")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "doctorId": 999,
                                  "reportFormat": "PDF",
                                  "doctorsId": [1],
                                  "dateStart": "2025-08-01",
                                  "dateEnd": "2025-08-31"
                                }
                                """))
                .andExpect(status().isNotFound());

        verifyNoInteractions(structureFeignClient);
        verifyNoInteractions(reportKafkaClient);
        verifyNoInteractions(reportLinkConsumer);
    }

    @ParameterizedTest
    @ValueSource(longs = {1L})
    void createReportForPatients_employeeStatusNotWork_forbidden(long doctorId) throws Exception {
        JwtAuthentication jwtAuth = createJwtAuth();

        when(jwtProvider.getTokenFromRequest(any())).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtAuth);

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(Set.of(doctorId)))
                .thenReturn(List.of(new GetEmployeeStatusDto(doctorId, "FIRED")));

        mockMvc.perform(post("/api/medical/director/analytic/visits-report")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "doctorId": 1,
                                  "reportFormat": "PDF",
                                  "doctorsId": [1],
                                  "dateStart": "2025-08-01",
                                  "dateEnd": "2025-08-31"
                                }
                                """))
                .andExpect(status().isForbidden());

        verify(structureFeignClient, times(1)).getEmployeeStatusByEmployeeIds(Set.of(doctorId));
        verifyNoInteractions(reportKafkaClient);
        verifyNoInteractions(reportLinkConsumer);
    }

    @ParameterizedTest
    @ValueSource(longs = {1L})
    void createReportForPatients_userNotOwnerOfDoctor_forbidden(long doctorId) throws Exception {
        JwtAuthentication jwtAuth = new JwtAuthentication();
        UUID differentUserId = UUID.fromString("5708767e-f51f-4dac-a4c9-828446473aa4");
        jwtAuth.setUserId(differentUserId);
        jwtAuth.setRoles(Set.of(new Role("DIRECTOR")));
        jwtAuth.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(any())).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtAuth);

        mockMvc.perform(post("/api/medical/director/analytic/visits-report")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "doctorId": 1,
                                  "reportFormat": "PDF",
                                  "doctorsId": [1],
                                  "dateStart": "2025-08-01",
                                  "dateEnd": "2025-08-31"
                                }
                                """))
                .andExpect(status().isForbidden());

        verifyNoInteractions(structureFeignClient);
        verifyNoInteractions(reportKafkaClient);
        verifyNoInteractions(reportLinkConsumer);
    }

    @ParameterizedTest
    @ValueSource(longs = {1L})
    void createReportForPatients_withExcelFormat_success(long doctorId) throws Exception {
        JwtAuthentication jwtAuth = createJwtAuth();

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtAuth);

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(Set.of(doctorId)))
                .thenReturn(List.of(new GetEmployeeStatusDto(doctorId, "WORK")));
        when(structureFeignClient.isDirectorOrIODirector(doctorId)).thenReturn(true);

        doNothing().when(reportKafkaClient).send(any());

        URI expectedLink = URI.create("http://localhost:9000/documents/1/excel-report.xlsx");
        when(reportLinkConsumer.waitForReportLink(doctorId))
                .thenReturn(CompletableFuture.completedFuture(expectedLink));

        mockMvc.perform(post("/api/medical/director/analytic/visits-report")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "doctorId": 1,
                          "reportFormat": "EXCEL",
                          "doctorsId": [1, 2],
                          "dateStart": "2025-08-01",
                          "dateEnd": "2025-08-31"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.link").value(expectedLink.toString()));

        verify(reportKafkaClient, times(1)).send(argThat(req ->
                req instanceof ReportGenerationRequest r &&
                        r.reportFormat() == ReportFormat.EXCEL
        ));
    }

    @ParameterizedTest
    @ValueSource(longs = {1L})
    void createReportForPatients_singleDoctor_success(long doctorId) throws Exception {
        JwtAuthentication jwtAuth = createJwtAuth();

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtAuth);

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(Set.of(doctorId)))
                .thenReturn(List.of(new GetEmployeeStatusDto(doctorId, "WORK")));
        when(structureFeignClient.isDirectorOrIODirector(doctorId)).thenReturn(true);

        doNothing().when(reportKafkaClient).send(any());

        URI expectedLink = URI.create("http://localhost:9000/documents/1/single-doctor-report.pdf");
        when(reportLinkConsumer.waitForReportLink(doctorId))
                .thenReturn(CompletableFuture.completedFuture(expectedLink));

        mockMvc.perform(post("/api/medical/director/analytic/visits-report")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "doctorId": 1,
                          "reportFormat": "PDF",
                          "doctorsId": [1],
                          "dateStart": "2025-08-01",
                          "dateEnd": "2025-08-31"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.link").value(expectedLink.toString()));

        verify(reportKafkaClient, times(1)).send(argThat(req ->
                req instanceof ReportGenerationRequest r &&
                        r.visitsCountByDoctor().get(1L) != null &&
                        r.visitsCountByDoctor().get(1L) == 115L &&  // 77 + 38 from additional appeals
                        r.visitsCountByDoctor().size() == 1
        ));
    }

    @ParameterizedTest
    @ValueSource(longs = {1L})
    void createReportForPatients_sameDateStartAndEnd_success(long doctorId) throws Exception {
        JwtAuthentication jwtAuth = createJwtAuth();

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtAuth);

        when(structureFeignClient.getEmployeeStatusByEmployeeIds(Set.of(doctorId)))
                .thenReturn(List.of(new GetEmployeeStatusDto(doctorId, "WORK")));
        when(structureFeignClient.isDirectorOrIODirector(doctorId)).thenReturn(true);

        doNothing().when(reportKafkaClient).send(any());

        URI expectedLink = URI.create("http://localhost:9000/documents/1/same-date-report.pdf");
        when(reportLinkConsumer.waitForReportLink(doctorId))
                .thenReturn(CompletableFuture.completedFuture(expectedLink));

        mockMvc.perform(post("/api/medical/director/analytic/visits-report")
                        .header("Authorization", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "doctorId": 1,
                          "reportFormat": "PDF",
                          "doctorsId": [1],
                          "dateStart": "2025-08-15",
                          "dateEnd": "2025-08-15"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.link").value(expectedLink.toString()));

        verify(reportKafkaClient, times(1)).send(any());
    }
}
