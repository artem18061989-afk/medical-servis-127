package academy.kata.mis.medicalservice.controller.internal.getTomorrowVisits;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.controller.internal.MedicalServiceController;
import academy.kata.mis.medicalservice.dto.feign.GetVisitTomorrowInfoDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@TestMethodOrder(OrderAnnotation.class)
@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS, value = "/scripts/controller.internal/getTomorrowVisits/getTomorrowVisits.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS, value = "/scripts/clear.sql")
@DisplayName("Тест internal контроллера getTomorrowVisits")
public class GetTomorrowVisitsIT extends ContextIT {

    @Autowired
    private MedicalServiceController controller;

    @Test
    @Order(1)
    @DisplayName("проверка, что приходят визиты на завтра")
    void returnsVisitsForTomorrow() throws Exception {
        String jsonResponse = mockMvc.perform(get("/internal/medical/visits/scheduled/tomorrow")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        List<GetVisitTomorrowInfoDto> visits = objectMapper.readValue(jsonResponse,
                objectMapper.getTypeFactory().constructCollectionType(List.class, GetVisitTomorrowInfoDto.class));
        assertEquals(5, visits.size());
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        for (GetVisitTomorrowInfoDto visit : visits) {
            LocalDateTime visitDateTime = visit.visitDateTime();
            assertEquals(tomorrow, visitDateTime.toLocalDate());
        }
    }

    @Test
    @Order(2)
    @DisplayName("проверка на отсутствующии визиты")
    @Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, value = "/scripts/clear.sql")
    void returnsEmptyListWhenNoVisits() throws Exception {
        String jsonResponse = mockMvc.perform(get("/internal/medical/visits/scheduled/tomorrow")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        List<GetVisitTomorrowInfoDto> visits = objectMapper.readValue(jsonResponse,
                objectMapper.getTypeFactory().constructCollectionType(List.class, GetVisitTomorrowInfoDto.class));

        assertTrue(visits.isEmpty());
    }
}