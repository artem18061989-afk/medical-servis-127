package academy.kata.mis.medicalservice.controller.internal.medical_service_controller;

import academy.kata.mis.medicalservice.ContextIT;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDateTime;


import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS, value = "/scripts/controller/internal/medical_service_controller/GetActiveDoctorsForPeriod.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS, value = "/scripts/clear.sql")
public class GetActiveDoctorsForPeriodIT extends ContextIT {
    @Test
    void getActiveDoctorsForPeriodIT_success() throws Exception {
        LocalDateTime startTime = LocalDateTime.now().minusDays(7);
        LocalDateTime endTime = LocalDateTime.now();

        mockMvc.perform(
                        get("/internal/medical/doctors/with/services/for/period")
                                .param("startTime", startTime.toString())
                                .param("endTime", endTime.toString())
                                .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$[0].employeeId", is(11)))
                .andExpect(jsonPath("$[0].departmentId", is(501)))
                .andExpect(jsonPath("$[0].visits", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$[0].visits[*].visitTime",
                        everyItem(allOf(
                                greaterThanOrEqualTo(startTime.toString()),
                                lessThanOrEqualTo(endTime.toString())
                        ))))
                .andExpect(jsonPath("$[0].visits[0].medicalServicesDep", hasSize(greaterThan(0))));
    }
}
