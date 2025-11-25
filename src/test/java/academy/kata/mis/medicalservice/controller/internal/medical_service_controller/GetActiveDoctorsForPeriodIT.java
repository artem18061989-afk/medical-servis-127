package academy.kata.mis.medicalservice.controller.internal.medical_service_controller;

import academy.kata.mis.medicalservice.ContextIT;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;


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
        LocalDate startTime = LocalDate.of(2024, 1, 10);
        LocalDate endTime = LocalDate.of(2024, 1, 17);

        mockMvc.perform(
                        get("/internal/medical/doctors/short-info/for/period")
                                .param("startTime", startTime.toString())
                                .param("endTime", endTime.toString())
                                .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4))) // 4 врача

                // все врачи присутствуют
                .andExpect(jsonPath("$[*].employeeId", containsInAnyOrder(1000, 1001, 1002, 1003)))

                // врач с employeeId=1000
                .andExpect(jsonPath("$[?(@.employeeId == 1000)].uuid", hasItem("123e4567-e89b-12d3-a456-426614174000")))
                .andExpect(jsonPath("$[?(@.employeeId == 1000)].personId", hasItem(5000)))
                .andExpect(jsonPath("$[?(@.employeeId == 1000)].departmentId", hasItem(100)))
                .andExpect(jsonPath("$[?(@.employeeId == 1000)].orgId", hasItem(1)))
                .andExpect(jsonPath("$[?(@.employeeId == 1000)].visitsId", hasItem(hasSize(3)))) // 3 визита

                // врач с employeeId=1001
                .andExpect(jsonPath("$[?(@.employeeId == 1001)].uuid", hasItem("123e4567-e89b-12d3-a456-426614174001")))
                .andExpect(jsonPath("$[?(@.employeeId == 1001)].personId", hasItem(5001)))
                .andExpect(jsonPath("$[?(@.employeeId == 1001)].departmentId", hasItem(101)))
                .andExpect(jsonPath("$[?(@.employeeId == 1001)].orgId", hasItem(1)))
                .andExpect(jsonPath("$[?(@.employeeId == 1001)].visitsId", hasItem(hasSize(2)))) // 2 визита

                // врача с employeeId=1002
                .andExpect(jsonPath("$[?(@.employeeId == 1002)].uuid", hasItem("123e4567-e89b-12d3-a456-426614174002")))
                .andExpect(jsonPath("$[?(@.employeeId == 1002)].personId", hasItem(5002)))
                .andExpect(jsonPath("$[?(@.employeeId == 1002)].departmentId", hasItem(102)))
                .andExpect(jsonPath("$[?(@.employeeId == 1002)].orgId", hasItem(2)))
                .andExpect(jsonPath("$[?(@.employeeId == 1002)].visitsId", hasItem(hasSize(2)))) // 2 визита

                // врача с employeeId=1003
                .andExpect(jsonPath("$[?(@.employeeId == 1003)].uuid", hasItem("123e4567-e89b-12d3-a456-426614174003")))
                .andExpect(jsonPath("$[?(@.employeeId == 1003)].personId", hasItem(5003)))
                .andExpect(jsonPath("$[?(@.employeeId == 1003)].departmentId", hasItem(103)))
                .andExpect(jsonPath("$[?(@.employeeId == 1003)].orgId", hasItem(2)))
                .andExpect(jsonPath("$[?(@.employeeId == 1003)].visitsId", hasItem(hasSize(2)))); // 2 визита
    }
}
