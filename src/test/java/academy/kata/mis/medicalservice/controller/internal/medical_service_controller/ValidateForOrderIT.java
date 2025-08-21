package academy.kata.mis.medicalservice.controller.internal.medical_service_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.contract.appeal.AppealValidationRequest;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDateTime;
import java.util.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS,
        value = "/scripts/controller/internal/medical_service_controller/ValidateForOrder.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS,
        value = "/scripts/clear.sql")
class ValidateForOrderIT extends ContextIT {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void validateForOrder_success() throws Exception {
        AppealValidationRequest request = new AppealValidationRequest(
                Set.of(52L),         // appealId из ValidateForOrder.sql
                AppealStatus.CLOSED,   // ожидаемый статус
                1L                   // organizationId
        );

        Map<LocalDateTime, List<Long>> appeal52Map = new HashMap<>();
        appeal52Map.put(LocalDateTime.parse("2025-05-10T19:29:01.392152"), Collections.emptyList());

        Map<Long, Map<LocalDateTime, List<Long>>> mockAppeal_visitTimeToMedicalServiseMap = new HashMap<>();
        mockAppeal_visitTimeToMedicalServiseMap.put(52L, appeal52Map);


        mockMvc.perform(post("/internal/medical/appeals/validate-for-order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(true))
                .andExpect(jsonPath("$.notFoundIds").isEmpty())
                .andExpect(jsonPath("$.invalidStatusIds").isEmpty())
                .andExpect(jsonPath("$.nonMatchingOrganization").isEmpty())
                .andExpect(content().json("""
                        {
                          "appeal_visitTimeToMedicalServiseMap": {
                            "52": {"2025-05-10T19:29:01.392152": []}
                          }
                        }
                        """, false));
    }


    @Test
    void validateForOrder_shouldFailWhenAppealNotFound() throws Exception {
        AppealValidationRequest request = new AppealValidationRequest(
                Set.of(9999L),       // несуществующий appealId
                AppealStatus.CLOSED,
                1L
        );

        mockMvc.perform(post("/internal/medical/appeals/validate-for-order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(false))
                .andExpect(jsonPath("$.notFoundIds[0]").isNotEmpty());
    }

    @Test
    void validateForOrder_shodFailWhenAppealIsHasInvalidStatus() throws Exception {
        AppealValidationRequest request = new AppealValidationRequest(
                Set.of(52L),       // несуществующий appealId
                AppealStatus.OPEN,
                1L);
        mockMvc.perform(post("/internal/medical/appeals/validate-for-order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(false))
                .andExpect(jsonPath("$.notFoundIds").isEmpty())
                .andExpect(jsonPath("$.invalidStatusIds").isNotEmpty());

    }

    @Test
    void validateForOrder_shodFailWhenAppealIsBelongToAnotherOrganization() throws Exception {
        AppealValidationRequest request = new AppealValidationRequest(
                Set.of(58L),       // несуществующий appealId
                AppealStatus.CLOSED,
                1L);
        mockMvc.perform(post("/internal/medical/appeals/validate-for-order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(false))
                .andExpect(jsonPath("$.notFoundIds").isEmpty())
                .andExpect(jsonPath("$.invalidStatusIds").isEmpty())
                .andExpect(jsonPath("$.nonMatchingOrganization").isNotEmpty());
    }


}