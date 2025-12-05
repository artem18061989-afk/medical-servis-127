package academy.kata.mis.medicalservice.controller.outer.director.director_analytic_controller;


import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorInformationDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.dto.entity.service.ServiceReportDto;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.EconomicFeignClient;
import academy.kata.mis.medicalservice.feign.ReportFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;
import java.util.Set;
import java.util.UUID;


import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS,
        value = "/scripts/controller/outer/director/director_analytic_controller/CreateReportForJob.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS, value = "/scripts/clear.sql")
public class CreateReportForJobIT extends ContextIT {

    private final String accessToken = "Bearer token";

    @MockBean
    private JwtProvider jwtProvider;
    @MockBean
    private StructureFeignClient structureFeignClient;
    @MockBean
    private EconomicFeignClient economicFeignClient;
    @MockBean
    private ReportFeignClient reportFeignClient;

    private final UUID directorUserId = UUID.fromString("10000000-0000-0000-0000-000000000001");

    private JwtAuthentication createJwtAuthentication() {
        JwtAuthentication jwtInfo = new JwtAuthentication();
        jwtInfo.setUserId(directorUserId);
        jwtInfo.setAuthenticated(true);
        jwtInfo.setRoles(Set.of(new Role("DIRECTOR")));
        return jwtInfo;
    }

    //Базовый, что все окей
    @Test
    public void createReportForJobIT() throws Exception {

        JwtAuthentication jwtAuthentication = createJwtAuthentication();

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtAuthentication);

        when(structureFeignClient.getEmployeeStatusByEmployeeId(1)).thenReturn(new GetEmployeeStatusDto(1, "WORK"));
        when(structureFeignClient.getDoctorInfo(1L)).thenReturn(new GetDoctorInformationDto(new PositionShortDto(1, "DIRECTOR"), null, null, null));
        when(economicFeignClient.getServicesWithPrices(any())).thenReturn(List.of(new ServiceReportDto(1L,
                1L, 1L, 1L, 1.0)));
        when(reportFeignClient.createExcelReportAndSendToFileApiService(any())).thenReturn("Link");
        when(reportFeignClient.createPdfReportAndSendToFileApiService(any())).thenReturn("Link");

        mockMvc.perform(get("/api/medical/director/analytic/get-report")
                        .header("Authorization", accessToken)
                        .param("doctorId", "1")
                        .param("reportFormat", "EXCEL")
                        .param("doctorsId", "2", "3")
                        .param("dateStart", "2020-01-01")
                        .param("dateEnd", "2020-01-30")
                )
                .andExpect(status().isOk());
    }

    //Нет визитов под выбранные параметры
    @Test
    public void createReportForJobNoVisits() throws Exception {

        JwtAuthentication jwtAuthentication = createJwtAuthentication();

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtAuthentication);

        when(structureFeignClient.getEmployeeStatusByEmployeeId(1)).thenReturn(new GetEmployeeStatusDto(1, "WORK"));
        when(structureFeignClient.getDoctorInfo(1L)).thenReturn(new GetDoctorInformationDto(new PositionShortDto(1, "DIRECTOR"), null, null, null));
        when(economicFeignClient.getServicesWithPrices(any())).thenReturn(List.of(new ServiceReportDto(1L,
                1L, 1L, 1L, 1.0)));
        when(reportFeignClient.createExcelReportAndSendToFileApiService(any())).thenReturn("Link");
        when(reportFeignClient.createPdfReportAndSendToFileApiService(any())).thenReturn("Link");

        mockMvc.perform(get("/api/medical/director/analytic/get-report")
                        .header("Authorization", accessToken)
                        .param("doctorId", "1")
                        .param("reportFormat", "EXCEL")
                        .param("doctorsId", "3", "5")
                        .param("dateStart", "2020-01-01")
                        .param("dateEnd", "2020-01-30")
                )
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Не найдено визитов под заданные параметры"));
    }

    //Время окончания выборки раньше начала
    @Test
    public void createReportForJobBadTimeParam() throws Exception {

        JwtAuthentication jwtAuthentication = createJwtAuthentication();

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtAuthentication);

        when(structureFeignClient.getEmployeeStatusByEmployeeId(1)).thenReturn(new GetEmployeeStatusDto(1, "WORK"));
        when(structureFeignClient.getDoctorInfo(1L)).thenReturn(new GetDoctorInformationDto(new PositionShortDto(1, "DIRECTOR"), null, null, null));
        when(economicFeignClient.getServicesWithPrices(any())).thenReturn(List.of(new ServiceReportDto(1L,
                1L, 1L, 1L, 1.0)));
        when(reportFeignClient.createExcelReportAndSendToFileApiService(any())).thenReturn("Link");
        when(reportFeignClient.createPdfReportAndSendToFileApiService(any())).thenReturn("Link");

        mockMvc.perform(get("/api/medical/director/analytic/get-report")
                        .header("Authorization", accessToken)
                        .param("doctorId", "1")
                        .param("reportFormat", "EXCEL")
                        .param("doctorsId", "1")
                        .param("dateStart", "2020-02-01")
                        .param("dateEnd", "2020-01-30")
                )
                .andExpect(status().isBadRequest())
                .andExpect(content().string("EndDate cannot be before StartDate"));
    }

    //Доктор не является директором в структрном сервисе
    @Test
    public void createReportForJobBadDirectorParam() throws Exception {

        JwtAuthentication jwtAuthentication = createJwtAuthentication();

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtAuthentication);

        when(structureFeignClient.getEmployeeStatusByEmployeeId(1)).thenReturn(new GetEmployeeStatusDto(1, "WORK"));
        when(structureFeignClient.getDoctorInfo(1L)).thenReturn(new GetDoctorInformationDto(new PositionShortDto(1, "ECONOMIST"), null, null, null));
        when(economicFeignClient.getServicesWithPrices(any())).thenReturn(List.of(new ServiceReportDto(1L,
                1L, 1L, 1L, 1.0)));
        when(reportFeignClient.createExcelReportAndSendToFileApiService(any())).thenReturn("Link");
        when(reportFeignClient.createPdfReportAndSendToFileApiService(any())).thenReturn("Link");

        mockMvc.perform(get("/api/medical/director/analytic/get-report")
                        .header("Authorization", accessToken)
                        .param("doctorId", "1")
                        .param("reportFormat", "EXCEL")
                        .param("doctorsId", "1")
                        .param("dateStart", "2020-02-01")
                        .param("dateEnd", "2020-01-30")
                )
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Doctor in request parameters is not a director"));
    }
}
