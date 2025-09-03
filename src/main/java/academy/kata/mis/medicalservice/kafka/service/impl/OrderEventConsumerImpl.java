package academy.kata.mis.medicalservice.kafka.service.impl;

import academy.kata.mis.medicalservice.dto.kafka.OrderCreatedEvent;
import academy.kata.mis.medicalservice.kafka.service.OrderEventConsumer;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.model.exception.AppealNotFoundException;
import academy.kata.mis.medicalservice.model.exception.InvalidAppealStatusException;
import academy.kata.mis.medicalservice.service.MedicalServiceBusinessService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumerImpl implements OrderEventConsumer {

    private final MedicalServiceBusinessService medicalServiceBusinessService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "${kafka.consumer.topic.order-events:order-events-topic}")
    public void consumeOrderEvent(String message) {
        try {
            OrderCreatedEvent event = objectMapper.readValue(message, OrderCreatedEvent.class);

            log.info("Received order event for order: {}, appeals: {}",
                    event.orderId(), event.appealIds());

            medicalServiceBusinessService.updateAppealsStatusAndOrderIds(
                    event.appealIds(),
                    AppealStatus.valueOf(event.newStatus()),
                    event.orderId()
            );

        } catch (AppealNotFoundException | InvalidAppealStatusException e) {
            log.warn("Business validation failed for message {}: {}", message, e.getMessage());
        } catch (Exception e) {
            log.error("Failed to process order event: {}", message, e);
        }
    }
}