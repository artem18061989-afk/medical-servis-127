package academy.kata.mis.medicalservice.controller.internal.medical_service_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.repository.AppealRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS,
        value = "/scripts/controller/internal/medical_service_controller/ValidateForOrder.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS,
        value = "/scripts/clear.sql")
class UpdateAppealsStatusAndOrderIdsIT extends ContextIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AppealRepository appealRepository;

    @Test
    @Transactional
    void updateAppealsStatusAndOrderIds_success() throws Exception {
        Set<Long> appealIds = Set.of(52L);
        String newStatus = "BLOCKED";
        Long orderId = 999L;

        // When: выполняем запрос на обновление
        mockMvc.perform(put("/internal/medical/appeals/update-status")
                        .param("status", newStatus)
                        .param("orderId", orderId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(appealIds)))
                .andExpect(status().isOk());

        // Then: проверяем изменения
        Appeal updatedAppeal = appealRepository.findById(52L).orElseThrow();

        assertThat(updatedAppeal.getStatus()).isEqualTo(AppealStatus.BLOCKED);
        assertThat(updatedAppeal.getOrderId()).isEqualTo(orderId);
    }

    @Test
    void updateAppealsStatusAndOrderIds_shouldNotUpdateNotCloseStatusAppeal() throws Exception {
        Set<Long> appealIds = Set.of(51L);
        String status = "BLOCKED";
        Long orderId = 123L;


        mockMvc.perform(put("/internal/medical/appeals/update-status")
                        .param("status", "BLOCKED")
                        .param("orderId", "123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(appealIds)))
                .andExpect(status().isBadRequest()) //400 ошибка
                .andExpect(result -> {
                    assertTrue(result.getResolvedException() instanceof RuntimeException);
                    assertEquals("Appeal with id : 51 don't have status CLOSED",
                            result.getResolvedException().getMessage());
                });

        // Проверяем, что статус не изменился
        Appeal notUpdatedAppeal = appealRepository.findById(51L).orElseThrow();
        assertThat(notUpdatedAppeal.getStatus()).isNotEqualTo(AppealStatus.BLOCKED);
        assertThat(notUpdatedAppeal.getOrderId()).isNull();

    }

    @Transactional
    @Test
    void updateAppealsStatusAndOrderIds_shouldUpdateMultipleAppeals() throws Exception {
        Set<Long> appealIds = Set.of(52L, 53L, 58L);
        String status = "BLOCKED";
        Long orderId = 456L;

        mockMvc.perform(put("/internal/medical/appeals/update-status")
                        .param("status", status)
                        .param("orderId", orderId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(appealIds)))
                .andExpect(status().isOk());

        Appeal appeal51 = appealRepository.findById(52L).orElseThrow();
        assertThat(appeal51.getStatus()).isEqualTo(AppealStatus.BLOCKED);
        assertThat(appeal51.getOrderId()).isEqualTo(orderId);

        Appeal appeal53 = appealRepository.findById(53L).orElseThrow();
        assertThat(appeal53.getStatus()).isEqualTo(AppealStatus.BLOCKED);
        assertThat(appeal53.getOrderId()).isEqualTo(orderId);

        Appeal appeal58 = appealRepository.findById(58L).orElseThrow();
        assertThat(appeal58.getStatus()).isEqualTo(AppealStatus.BLOCKED);
        assertThat(appeal58.getOrderId()).isEqualTo(orderId);
    }

    @Test
    void updateAppealsStatusAndOrderIds_withNonExistingAppeal_shouldReturnNotFound() throws Exception {
        Set<Long> appealIds = Set.of(999L);
        String status = "OPEN";
        Long orderId = 123L;

        mockMvc.perform(put("/internal/medical/appeals/update-status")
                        .param("status", status)
                        .param("orderId", orderId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(appealIds)))
                .andExpect(status().isNotFound());
    }

}