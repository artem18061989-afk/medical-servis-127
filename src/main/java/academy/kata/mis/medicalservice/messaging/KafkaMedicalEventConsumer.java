package academy.kata.mis.medicalservice.messaging;

import academy.kata.mis.medicalservice.dto.contract.replication.MedicalServiceReplicationEventShort;
import academy.kata.mis.medicalservice.model.enums.OperationTypeForMedicalService;
import academy.kata.mis.medicalservice.processor.MedicalEventProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaMedicalEventConsumer {

    private final MedicalEventProcessor eventProcessor;

    @KafkaListener(
            topics = "${kafka.consumer.topic.medical-events}",
            groupId = "${kafka.consumer.group-id}"
    )
    public void consumeMedicalEvent(
            @Payload MedicalServiceReplicationEventShort event,
            @Header(KafkaHeaders.RECEIVED_KEY) String operationType,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        log.debug("Received event [{}] from partition {} offset {}", event.identifier(), partition, offset);

        try {
            OperationTypeForMedicalService operation = OperationTypeForMedicalService.valueOf(operationType);
            eventProcessor.processEvent(operation, event);
        } catch (Exception ex) {
            log.error("Error processing event {}: {}", event.identifier(), ex.getMessage());
            throw ex;
        }
    }
}
