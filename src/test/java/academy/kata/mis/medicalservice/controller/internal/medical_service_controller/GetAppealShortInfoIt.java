package academy.kata.mis.medicalservice.controller.internal.medical_service_controller;

import academy.kata.mis.medicalservice.ContextIT;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS, value = "/scripts/controller/internal/medical_service_controller/GetAppealShortInfo.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS, value = "/scripts/clear.sql")
public class GetAppealShortInfoIt extends ContextIT {
    @Test
    void getAppealShortInfo_success() throws Exception {
        String visitIdsParam = "2001,2002,2003";

        mockMvc.perform(
                        get("/internal/medical/appeal/short-info")
                                .param("visitIds", visitIdsParam)
                                .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))

                .andExpect(jsonPath("$[*].employeeId", containsInAnyOrder(1001, 1002, 1003)))
                .andExpect(jsonPath("$[*].orderId", containsInAnyOrder(5001, 5002, 5003)))
                .andExpect(jsonPath("$[*].visitWithServise[0].id", containsInAnyOrder(2001, 2002, 2003)))

                .andExpect(jsonPath("$[0].employeeId", is(1001)))
                .andExpect(jsonPath("$[0].orderId", is(5001)))
                .andExpect(jsonPath("$[0].visitWithServise[0].id", is(2001)))
                .andExpect(jsonPath("$[0].visitWithServise[0].medicalService", hasSize(2)))
                .andExpect(jsonPath("$[0].visitWithServise[0].medicalService[0].serviceId", is(301)))
                .andExpect(jsonPath("$[0].visitWithServise[0].medicalService[0].name", is("Общий анализ крови")))
                .andExpect(jsonPath("$[0].visitWithServise[0].medicalService[0].identifier", is("LAB-001")))
                .andExpect(jsonPath("$[0].visitWithServise[0].medicalService[1].serviceId", is(302)))
                .andExpect(jsonPath("$[0].visitWithServise[0].medicalService[1].name", is("Консультация терапевта")))
                .andExpect(jsonPath("$[0].visitWithServise[0].medicalService[1].identifier", is("CONS-101")))

                .andExpect(jsonPath("$[1].employeeId", is(1002)))
                .andExpect(jsonPath("$[1].orderId", is(5002)))
                .andExpect(jsonPath("$[1].visitWithServise[0].id", is(2002)))
                .andExpect(jsonPath("$[1].visitWithServise[0].medicalService", hasSize(1)))
                .andExpect(jsonPath("$[1].visitWithServise[0].medicalService[0].serviceId", is(302)))
                .andExpect(jsonPath("$[1].visitWithServise[0].medicalService[0].name", is("Консультация терапевта")))
                .andExpect(jsonPath("$[1].visitWithServise[0].medicalService[0].identifier", is("CONS-101")))

                .andExpect(jsonPath("$[2].employeeId", is(1003)))
                .andExpect(jsonPath("$[2].orderId", is(5003)))
                .andExpect(jsonPath("$[2].visitWithServise[0].id", is(2003)))
                .andExpect(jsonPath("$[2].visitWithServise[0].medicalService", hasSize(3)))
                .andExpect(jsonPath("$[2].visitWithServise[0].medicalService[0].serviceId", is(301)))
                .andExpect(jsonPath("$[2].visitWithServise[0].medicalService[0].name", is("Общий анализ крови")))
                .andExpect(jsonPath("$[2].visitWithServise[0].medicalService[0].identifier", is("LAB-001")))
                .andExpect(jsonPath("$[2].visitWithServise[0].medicalService[1].serviceId", is(302)))
                .andExpect(jsonPath("$[2].visitWithServise[0].medicalService[1].name", is("Консультация терапевта")))
                .andExpect(jsonPath("$[2].visitWithServise[0].medicalService[1].identifier", is("CONS-101")))
                .andExpect(jsonPath("$[2].visitWithServise[0].medicalService[2].serviceId", is(303)))
                .andExpect(jsonPath("$[2].visitWithServise[0].medicalService[2].name", is("ЭКГ")))
                .andExpect(jsonPath("$[2].visitWithServise[0].medicalService[2].identifier", is("CARD-011")));
    }
}